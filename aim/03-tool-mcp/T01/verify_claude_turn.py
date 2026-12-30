"""Replay a Claude-shaped batch without sending data to an external provider."""

import json

from claude_turn import MODELS, run_turn
from tool import IssueHost, TOOL


def check(condition):
    if not condition:
        raise AssertionError("Claude turn contract mismatch")


def tool_block(call_id, issue_id):
    return {"type": "tool_use", "id": call_id, "name": TOOL["name"], "input": {"issue_id": issue_id}}


def verify(model):
    requests = []
    parallel = [tool_block("use_success", "AIM-101"), tool_block("use_missing", "AIM-999")]
    host = IssueHost()

    def send(payload):
        requests.append(payload)
        if len(requests) == 1:
            return {"stop_reason": "tool_use", "content": parallel}
        return {"stop_reason": "end_turn", "content": [{"type": "text", "text": "Fixture complete."}]}

    answer = run_turn(send, model, "Check AIM-101 and AIM-999.", host=host)
    check(len(requests) == 2 and answer["stop_reason"] == "end_turn")
    initial, followup = requests
    check(initial["tool_choice"] == {"type": "auto"})
    check(followup["tool_choice"] == {"type": "none"})
    check(all(payload["model"] == model and payload["tools"][0]["strict"] is True
              and payload["tools"][0]["input_schema"]["additionalProperties"] is False
              for payload in requests))
    check(followup["messages"][:1] == initial["messages"] and len(followup["messages"]) == 3)
    check(followup["messages"][1] == {"role": "assistant", "content": parallel})
    message = followup["messages"][2]
    check(message["role"] == "user")
    first, second = message["content"]
    check([block["tool_use_id"] for block in message["content"]] == ["use_success", "use_missing"])
    check(all(block["type"] == "tool_result" for block in message["content"]))
    check(not first["is_error"] and json.loads(first["content"])["status"] == "IN_PROGRESS")
    error = json.loads(second["content"])
    check(second["is_error"] and error["code"] == "ISSUE_NOT_FOUND" and "exact issue ID" in error["reason"])
    check(host.lookup_count == 2)
    return {"model": model, "requests": requests, "fixture_reads": host.lookup_count}


if __name__ == "__main__":
    print(json.dumps({"transport": "offline fixture", "runs": [verify(model) for model in MODELS]}, indent=2))
