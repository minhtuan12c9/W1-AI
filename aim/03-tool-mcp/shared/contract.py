"""Shared contract for the T02 issue server and T03 host policy."""

import json
from pathlib import Path

from jsonschema import Draft202012Validator

HERE = Path(__file__).resolve().parent
POLICY = json.loads((HERE / "policy.json").read_text(encoding="utf-8"))
FIXTURE = HERE.parent / "T01" / "issues.json"
SEARCH = "search_issues"
RESOURCE = "aim://issues/guide"
PROMPT = "summarize_issue_search"
DESCRIPTION = "Read matching issue IDs and statuses from the synthetic AIM catalog."
MAX_MATCHES = 20
SCHEMA = {
    "type": "object",
    "required": ["query"],
    "additionalProperties": False,
    "properties": {
        "query": {"type": "string", "minLength": 1, "maxLength": 32,
                  "pattern": r"^[A-Za-z0-9_-]+(?![\s\S])",
                  "description": "Case-insensitive issue ID or status substring, e.g. AIM-102 or OPEN."},
        "include_done": {"type": "boolean", "default": False,
                         "description": "Also search completed issues. The host asks for approval."},
        "limit": {"type": "integer", "minimum": 1, "maximum": MAX_MATCHES, "default": MAX_MATCHES,
                  "description": "Maximum matches. Narrow the query when truncated is true."},
    },
}
VALIDATOR = Draft202012Validator(SCHEMA)


def host_decision(name, arguments):
    rule = POLICY["tools"].get(name)
    if rule is None or rule["decision"] != "allow":
        return POLICY["default"]
    return "ask" if arguments.get(rule["ask_on"]) is True else "allow"


def server_allows(name):
    rule = POLICY["tools"].get(name)
    return bool(rule and rule["decision"] == "allow" and rule["scope"] in POLICY["server_scopes"])


def error(code, message):
    return {"code": code, "message": message}
