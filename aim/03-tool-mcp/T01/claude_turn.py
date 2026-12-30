"""Bounded Claude Messages tool turn using the T01 issue host."""

import json

from tool import IssueHost, MAX_CALLS, TOOL

MODELS = ("claude-opus-5-5", "claude-sonnet-5-5")
STRICT_TOOL = {
    "name": TOOL["name"],
    "description": TOOL["description"],
    "strict": True,
    "input_schema": {
        "type": "object",
        "properties": {"issue_id": {"type": "string", "description": "Exact ID such as AIM-101."}},
        "required": ["issue_id"],
        "additionalProperties": False,
    },
}


def request(model, messages, *, allow_tools):
    return {
        "model": model,
        "messages": messages,
        "max_tokens": 512,
        "tools": [STRICT_TOOL],
        "tool_choice": {"type": "auto" if allow_tools else "none"},
    }


def run_turn(send, model, question, *, host=None):
    """Send at most two requests and return the final model response."""
    history = [{"role": "user", "content": question}]
    reply = send(request(model, history, allow_tools=True))
    if reply["stop_reason"] != "tool_use":
        return reply

    calls = [block for block in reply["content"] if block["type"] == "tool_use"]
    ids = [call["id"] for call in calls]
    if not 1 <= len(calls) <= MAX_CALLS or len(set(ids)) != len(ids):
        raise ValueError("Missing, duplicate, or excessive tool calls")
    host = host if host is not None else IssueHost()
    results = [
        host.dispatch(call["id"], call["name"], json.dumps(call["input"], ensure_ascii=False))
        for call in calls
    ]
    continuation = [
        *history,
        {"role": "assistant", "content": reply["content"]},
        {"role": "user", "content": results},
    ]
    return send(request(model, continuation, allow_tools=False))
