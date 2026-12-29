"""Read-only issue lookup and host validation for AIM T01."""

import json
from pathlib import Path
import re

from jsonschema import Draft202012Validator

TOOL = {
    "name": "get_issue_status",
    "description": (
        "Read the current status of one synthetic project issue by its explicit AIM issue ID. "
        "Use for status lookups only. Never guess a missing ID or use this tool to list, create, "
        "or update issues. Returns the issue ID and status."
    ),
    "input_schema": {
        "type": "object",
        "properties": {
            "issue_id": {
                "type": "string",
                "pattern": r"^AIM-[1-9][0-9]{0,4}(?![\s\S])",
                "description": "Exact, case-sensitive ID, for example AIM-101.",
            }
        },
        "required": ["issue_id"],
        "additionalProperties": False,
    },
}
Draft202012Validator.check_schema(TOOL["input_schema"])
VALIDATOR = Draft202012Validator(TOOL["input_schema"])
ARGUMENT_ERROR = {
    "type": "Pass an object with issue_id as a string, for example AIM-101.",
    "required": "Supply the required field issue_id, for example AIM-101.",
    "pattern": "Use AIM- followed by 1 to 5 digits with no leading zero, e.g. AIM-101.",
    "additionalProperties": "Remove extra fields and send only issue_id.",
}
FIXTURE = Path(__file__).with_name("issues.json")
MAX_CALLS = 6
MAX_ARGUMENT_CHARS = 512


def read_issue_status(issue_id):
    issues = json.loads(FIXTURE.read_text(encoding="utf-8"))
    return issues.get(issue_id)


def unique_object(pairs):
    result = dict(pairs)
    if len(result) != len(pairs):
        raise ValueError("duplicate field")
    return result


def reject_constant(_):
    raise ValueError("non-JSON constant")


def parse_arguments(raw):
    if not isinstance(raw, str) or len(raw) > MAX_ARGUMENT_CHARS:
        raise ValueError("argument size or type")
    return json.loads(raw, object_pairs_hook=unique_object, parse_constant=reject_constant)


def tool_result(call_id, body, *, is_error=False):
    return {
        "type": "tool_result",
        "tool_use_id": call_id,
        "is_error": is_error,
        "content": json.dumps(body, ensure_ascii=False),
    }


class IssueHost:
    """One host per conversation. The lookup dependency makes execution observable."""

    def __init__(self, lookup=read_issue_status):
        self.lookup = lookup
        self.call_ids = set()
        self.seen = set()
        self.lookup_count = 0

    def dispatch(self, call_id, name, raw_arguments):
        # A malformed envelope cannot be correlated. The caller must stop the turn.
        if not isinstance(call_id, str) or not re.fullmatch(r"[A-Za-z0-9_-]{1,96}", call_id):
            raise ValueError("Missing or invalid tool call ID")
        if call_id in self.call_ids:
            raise ValueError("Duplicate tool call ID")
        if len(self.call_ids) >= MAX_CALLS:
            return tool_result(call_id, {"code": "CALL_LIMIT", "reason": "Stop calling tools."},
                               is_error=True)
        self.call_ids.add(call_id)

        def error(code, reason):
            return tool_result(call_id, {"code": code, "reason": reason}, is_error=True)

        if name != TOOL["name"]:
            return error("UNKNOWN_TOOL", "Use get_issue_status for issue status only.")
        try:
            arguments = parse_arguments(raw_arguments)
        except (ValueError, RecursionError):
            return error("INVALID_JSON", "Send one JSON object with one issue_id field.")
        violation = next(VALIDATOR.iter_errors(arguments), None)
        if violation is not None:
            message = ARGUMENT_ERROR.get(violation.validator, "Send a valid issue_id.")
            return error("INVALID_ARGUMENTS", message)

        issue_id = arguments["issue_id"]
        if issue_id in self.seen:
            return error("REPEATED_CALL", "Reuse the previous result for this issue.")
        self.seen.add(issue_id)
        self.lookup_count += 1
        try:
            status = self.lookup(issue_id)
        except (OSError, ValueError):
            return error("LOOKUP_FAILED", "Fixture lookup unavailable. Report that status is unverified.")
        if status is None:
            return error("ISSUE_NOT_FOUND", "Check the exact issue ID with the user.")
        return tool_result(call_id, {"issue_id": issue_id, "status": status})
