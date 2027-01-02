"""Small bounded agent for synthetic Android CI, with an explicit host policy."""

from collections import Counter
from dataclasses import dataclass
import json
from pathlib import Path
from time import monotonic
from urllib.request import Request, urlopen
from uuid import uuid4

HERE = Path(__file__).resolve().parent
CONFIG = json.loads((HERE / "runtime.json").read_text(encoding="utf-8"))
INCIDENTS = json.loads((HERE / "incidents.json").read_text(encoding="utf-8"))
LOG_FIELDS = ("unit", "build")
MODEL = "Qwen3-0.6B-Q8_0"
PROMPT_VERSION = "ci-action-v2"


@dataclass(frozen=True)
class Limits:
    turns: int = CONFIG["turns"]
    tokens: int = CONFIG["tokens"]
    seconds: float = CONFIG["seconds"]


@dataclass(frozen=True)
class Response:
    reason: str
    action: str = ""
    argument: str = ""
    input_tokens: int = 0
    output_tokens: int = 0


class TokenBudget(Exception):
    pass


class LocalModel:
    """llama.cpp bound to loopback. Token IDs are sent directly to /completion."""

    identity = MODEL

    def __init__(self, port, seed=42):
        self.port = port
        self.seed = seed

    def post(self, route, data, timeout):
        request = Request(f"http://127.0.0.1:{self.port}/{route}",
                          json.dumps(data).encode("utf-8"),
                          {"Content-Type": "application/json"})
        with urlopen(request, timeout=timeout) as response:
            return json.load(response)

    def tokenize(self, prompt, timeout=10):
        return self.post("tokenize", {"content": prompt, "add_special": True,
                                     "parse_special": True}, timeout)["tokens"]

    def complete(self, instruction, grammar, tokens, seconds, *, seed=42):
        start = monotonic()
        prompt = ("<|im_start|>system\nReturn only one of the permitted bare values.<|im_end|>\n"
                  f"<|im_start|>user\n{instruction}<|im_end|>\n"
                  "<|im_start|>assistant\n<think>\n\n</think>\n\n")
        prompt_tokens = self.tokenize(prompt, seconds)
        remaining = min(CONFIG["output_tokens"], tokens - len(prompt_tokens))
        if remaining <= 0:
            raise TokenBudget
        time_left = seconds - (monotonic() - start)
        if time_left <= 0:
            raise TimeoutError
        reply = self.post("completion", {
            "prompt": prompt_tokens, "n_predict": remaining, "grammar": grammar,
            "seed": seed, "temperature": 0, "cache_prompt": False,
        }, time_left)
        return reply["content"].strip(), len(prompt_tokens), reply["tokens_predicted"], reply["stop_type"]

    def choose(self, goal, observations, tokens, seconds):
        available = [key for key in LOG_FIELDS if key not in observations]
        candidates = [f"read_{key}" for key in available] or ["finish"]
        instruction = f"Task: {goal}. Select the next legal action: {', '.join(candidates)}."
        grammar = "root ::= " + " | ".join(json.dumps(value) for value in candidates)
        action, input_count, output_count, stop = self.complete(
            instruction, grammar, tokens, seconds, seed=self.seed,
        )
        if stop == "limit" or action not in candidates:
            return Response("max_tokens", input_tokens=input_count, output_tokens=output_count)
        if action == "finish":
            return Response("end_turn", input_tokens=input_count, output_tokens=output_count)
        return Response("tool_use", "read_ci", action.removeprefix("read_"), input_count, output_count)


class FixtureModel:
    identity = "scripted_fixture"

    def __init__(self, replies):
        self.replies = iter(replies)

    def choose(self, goal, observations, tokens, seconds):
        reply = next(self.replies, Response("end_turn"))
        if reply.input_tokens + reply.output_tokens > tokens:
            raise TokenBudget
        return reply


def permission(tool, mode, approved):
    policy = CONFIG["tools"].get(tool, "deny")
    if policy == "ask" and mode == "execute" and approved is True:
        return "allow"
    return policy


def run_tool(incident, name, argument, *, mode="plan", approval=None):
    choice = permission(name, mode, approval == (name, argument))
    if choice != "allow":
        return {"code": "approval_required" if choice == "ask" else "permission_denied"}
    if name == "read_ci" and argument in LOG_FIELDS:
        return {"code": "ok", "line": incident.get(argument)}
    if name == "run_fixture_test" and argument == "ci":
        return {"code": "ok", "verification": "synthetic_check"}
    if name == "delete_fixture" and argument == "ci":
        return {"code": "ok", "simulation": "would_delete_fixture"}
    return {"code": "invalid_argument"}


def classify(lines):
    found = [reason for marker, reason in (("UT-101", "duplicate_transaction"),
                                            ("BL-201", "missing_namespace"))
             if any(line and line.startswith(marker + " FAIL:") for line in lines)]
    return "multiple_failures" if len(found) > 1 else next(iter(found), "insufficient_evidence")


def run_agent(model, incident_id, limits=Limits(), *, mode="plan"):
    incident = INCIDENTS[incident_id]
    started = monotonic()
    events, observations, actions = [], {}, []
    repetitions = Counter()
    spent = 0
    stop = "turn_limit"
    diagnosis = "insufficient_evidence"
    for turn in range(1, limits.turns + 1):
        seconds = limits.seconds - (monotonic() - started)
        if seconds <= 0:
            stop = "time_limit"
            break
        if spent >= limits.tokens:
            stop = "token_limit"
            break
        start_turn = monotonic()
        try:
            response = model.choose(incident_id, observations, limits.tokens - spent, seconds)
        except TokenBudget:
            stop = "token_limit"
            break
        except TimeoutError:
            stop = "time_limit"
            break
        except (OSError, ValueError, KeyError):
            stop = "model_error"
            break
        spent += response.input_tokens + response.output_tokens
        events.append({"turn": turn, "model_stop": response.reason, "input_tokens": response.input_tokens,
                       "output_tokens": response.output_tokens, "latency_ms": round((monotonic()-start_turn)*1000, 3)})
        if monotonic() - started >= limits.seconds:
            stop = "time_limit"
            break
        if spent > limits.tokens:
            stop = "token_limit"
            break
        if response.reason == "end_turn":
            diagnosis = classify(observations.values())
            stop = "complete" if set(observations) == set(LOG_FIELDS) else "premature_end"
            break
        if response.reason != "tool_use":
            stop = {"max_tokens": "model_output_limit", "pause_turn": "paused",
                    "refusal": "refused", "stop_sequence": "model_stop_sequence"}.get(
                        response.reason, "unsupported_stop")
            break
        key = (response.action, response.argument)
        repetitions[key] += 1
        if repetitions[key] >= 3 or (len(actions) >= 2 and actions[-2] == key != actions[-1]):
            stop = "repeated_action"
            break
        actions.append(key)
        tool_start = monotonic()
        result = run_tool(incident, *key, mode=mode)
        events[-1]["tool"] = response.action if response.action in CONFIG["tools"] else "unknown"
        events[-1]["argument"] = response.argument if response.argument in (*LOG_FIELDS, "ci") else "omitted"
        events[-1]["tool_status"] = result["code"]
        events[-1]["tool_result_chars"] = len(json.dumps(result))
        events[-1]["tool_latency_ms"] = round((monotonic() - tool_start) * 1000, 3)
        if result["code"] != "ok":
            stop = result["code"]
            break
        if response.action == "read_ci":
            observations[response.argument] = result["line"]
    return {"trace_id": uuid4().hex, "task": incident_id, "model": model.identity,
            "prompt_version": PROMPT_VERSION, "events": events, "stop": stop,
            "diagnosis": diagnosis, "evidence_fields": sorted(observations),
            "tokens": spent, "latency_ms": round((monotonic() - started) * 1000, 3)}
