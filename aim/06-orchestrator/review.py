"""Routing, safe retries, and evidence-linked synthesis on synthetic CI fixtures."""

from concurrent.futures import ThreadPoolExecutor
from dataclasses import dataclass
import json
from pathlib import Path
import random
from time import monotonic, sleep

ROOT = Path(__file__).resolve().parents[1]
DATA = json.loads((ROOT / "04-agent/shared/incidents.json").read_text(encoding="utf-8"))
DOMAINS = ("unit", "build")
MAX_WORKERS = 2


def worker(incident, domain):
    line = incident.get(domain)
    return {"worker": domain, "evidence": line} if line and " FAIL:" in line else None


def route(incident):
    return tuple(key for key in DOMAINS if key in incident)[:MAX_WORKERS]


def compare():
    labels = {"CI-UNIT": ["unit"], "CI-BUILD": ["build"], "CI-MIXED": ["unit", "build"], "CI-EMPTY": []}
    rows = []
    for key, expected in labels.items():
        baseline_targets = route(DATA[key])[:1]
        baseline = [value for w in baseline_targets if (value := worker(DATA[key], w))]
        targets = route(DATA[key])
        with ThreadPoolExecutor(max_workers=MAX_WORKERS) as pool:
            results = [value for value in pool.map(lambda w: worker(DATA[key], w), targets) if value]
        row = {"task": key, "expected": expected, "baseline_workers": list(baseline_targets),
               "dispatch": list(targets), "worker_outputs": results,
               "baseline_exact": [w["worker"] for w in baseline] == expected,
               "orchestrated_exact": [w["worker"] for w in results] == expected}
        rows.append(row)
    assert sum(r["baseline_exact"] for r in rows) == 3
    assert all(r["orchestrated_exact"] for r in rows)
    return {"max_workers": MAX_WORKERS, "calls_per_task_budget": MAX_WORKERS,
            "llm_tokens": 0, "rows": rows}


@dataclass(frozen=True)
class Outcome:
    status: int
    value: str | None = None
    retry_after: float = 0


def retryable(status):
    return status in (408, 429) or 500 <= status <= 599


def run_with_budget(operations, *, max_calls, seconds, max_retries=1):
    """One retry owner. Ops are synthetic read functions with explicit permissions."""
    started = monotonic()
    events, verified = [], {}
    jitter = random.Random(42)
    calls = failures = 0
    for name, execute, idempotent in operations[:MAX_WORKERS]:
        for attempt in range(max_retries + 1):
            time_left = seconds - (monotonic() - started)
            if calls >= max_calls or time_left <= 0:
                return {"status": "budget_exhausted", "best_so_far": verified, "events": events}
            try:
                reply = execute(time_left)
            except TimeoutError:
                reply = Outcome(408)
            calls += 1
            event = {"worker": name, "attempt": attempt + 1, "status": reply.status}
            events.append(event)
            time_left = seconds - (monotonic() - started)
            if time_left <= 0:
                return {"status": "budget_exhausted", "best_so_far": verified, "events": events}
            if reply.status == 200:
                verified[name] = reply.value
                break
            failures += 1
            if not idempotent or not retryable(reply.status) or attempt == max_retries:
                break
            delay = max(reply.retry_after, 0.005 * 2**attempt + jitter.uniform(0, 0.002))
            if calls >= max_calls or delay >= time_left:
                return {"status": "budget_exhausted", "best_so_far": verified, "events": events}
            event["backoff_ms"] = round(delay * 1000, 3)
            sleep(delay)
    return {"status": "partial" if failures and len(verified) < len(operations) else "complete",
            "best_so_far": verified, "events": events}


def replay(*responses):
    queue = iter(responses)

    def execute(_):
        reply = next(queue)
        if isinstance(reply, Exception):
            raise reply
        return reply
    return execute


def retry_demo():
    retry = run_with_budget([
        ("unit", replay(TimeoutError(), Outcome(200, "UT-101")), True),
        ("build", replay(Outcome(403)), True),
    ], max_calls=3, seconds=1)
    budget = run_with_budget([
        ("unit", replay(Outcome(200, "UT-101")), True),
        ("build", replay(Outcome(429, retry_after=0.1)), True),
    ], max_calls=2, seconds=1)
    no_repeat = run_with_budget([("simulated_write", replay(Outcome(503)), False)], max_calls=2, seconds=1)
    limited_time = run_with_budget([("unit", replay(Outcome(429, retry_after=2)), True)], max_calls=2, seconds=1)
    assert [e["status"] for e in retry["events"]] == [408, 200, 403]
    assert retry["events"][0]["backoff_ms"] > 0
    assert budget["status"] == "budget_exhausted" and budget["best_so_far"] == {"unit": "UT-101"}
    assert no_repeat["status"] == "partial" and len(no_repeat["events"]) == 1
    assert limited_time["status"] == "budget_exhausted" and len(limited_time["events"]) == 1
    return {"timeout_recovered_and_permission_denied": retry, "budget_exhausted": budget,
            "non_idempotent_not_retried": no_repeat, "retry_after_exceeds_time": limited_time}


def grade(candidate, outputs):
    supported = {item["worker"]: item["evidence"] for item in outputs}
    matches = {item["worker"] for item in candidate if supported.get(item["worker"]) == item["evidence"]}
    grounded = all(supported.get(item["worker"]) == item["evidence"] for item in candidate)
    coverage = len(matches) / max(1, len(supported))
    return {"grounded": grounded, "coverage": coverage, "score": 60 * grounded + 40 * coverage}


def aggregate(candidate, outputs, max_rounds=2):
    best, score = candidate, grade(candidate, outputs)
    rounds = [{"candidate": best, "grade": score}]
    for _ in range(max_rounds):
        if score["score"] == 100:
            break
        repaired = list(outputs)
        new_score = grade(repaired, outputs)
        rounds.append({"candidate": repaired, "grade": new_score})
        if new_score["score"] <= score["score"]:
            break
        best, score = repaired, new_score
    return {"rounds": rounds, "accepted": score["score"] == 100,
            "max_revisions": max_rounds, "final": best if score["grounded"] else []}


def main():
    comparisons = compare()
    combined = comparisons["rows"][2]["worker_outputs"]
    synthesis = aggregate([combined[0], {"worker": "other", "evidence": "Unsupported claim."}], combined)
    assert synthesis["accepted"] and synthesis["final"] == combined
    assert [r["grade"]["score"] for r in synthesis["rounds"]] == [20, 100]
    print(json.dumps({"routing": comparisons, "retry": retry_demo(), "synthesis": synthesis}, indent=2))


if __name__ == "__main__":
    main()
