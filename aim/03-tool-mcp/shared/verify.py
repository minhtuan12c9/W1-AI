"""Exercise real MCP subprocesses and write evidence only after every check passes."""

import argparse
import asyncio
from hashlib import sha256
import json
import os
from pathlib import Path
import tempfile
from unittest.mock import patch
from uuid import uuid4

from pydantic import AnyUrl

from client import connection, host_call
from contract import FIXTURE, PROMPT, RESOURCE, SEARCH


def verify(condition, description):
    if not condition:
        raise AssertionError(description)


async def architecture():
    async with connection() as (session, initialized):
        capabilities = initialized.capabilities.model_dump(exclude_none=True)
        verify({"tools", "resources", "prompts"} <= capabilities.keys(), "capability discovery")
        tools = await session.list_tools()
        verify([tool.name for tool in tools.tools] == [SEARCH], "read-only tool discovery")
        resources = await session.list_resources()
        verify([str(resource.uri) for resource in resources.resources] == [RESOURCE], "resource discovery")
        guide = await session.read_resource(AnyUrl(RESOURCE))
        verify(len(guide.contents) == 1 and "Synthetic catalog" in guide.contents[0].text, "resource read")
        prompts = await session.list_prompts()
        verify([prompt.name for prompt in prompts.prompts] == [PROMPT], "prompt discovery")
        template = await session.get_prompt(PROMPT)
        verify(template.messages[0].role == "user" and "Summarize" in template.messages[0].content.text,
               "prompt retrieval")
        args = {"query": "aim-102"}
        found = await host_call(session, SEARCH, args)
        verify(not found["is_error"] and found["result"] == {"matches": [
            {"issue_id": "AIM-102", "status": "OPEN"},
        ]}, "actual fixture lookup")
        empty = await host_call(session, SEARCH, {"query": "AIM-999"})
        verify(not empty["is_error"] and empty["result"] == {"matches": []}, "empty result")
        invalid = await session.call_tool(SEARCH, {"query": 102})
        verify(invalid.isError and invalid.structuredContent["code"] == "INVALID_ARGUMENTS",
               "server schema validation")
        limited = await host_call(session, SEARCH, {"query": "AIM-", "limit": 1})
        verify(not limited["is_error"] and limited["result"] == {
            "matches": [{"issue_id": "AIM-101", "status": "IN_PROGRESS"}], "truncated": True,
        }, "bounded search and explicit truncation")
        for limit in (0, 21, 1.5, True):
            rejected = await session.call_tool(SEARCH, {"query": "AIM-", "limit": limit})
            verify(rejected.isError and rejected.structuredContent["code"] == "INVALID_ARGUMENTS",
                   "server rejects invalid limits")
    return {
        "transport": "stdio", "protocol": initialized.protocolVersion,
        "server": initialized.serverInfo.name, "capabilities": sorted(capabilities),
        "tools": [t.name for t in tools.tools], "resources": [str(r.uri) for r in resources.resources],
        "resource_text": guide.contents[0].text, "prompts": [p.name for p in prompts.prompts],
        "prompt_text": template.messages[0].content.text,
        "search": {"tool": SEARCH, "arguments": args, **found},
        "no_match": empty, "invalid_input": invalid.structuredContent,
        "limited_search": limited, "invalid_limits_checked": [0, 21, 1.5, True],
    }


async def permissions():
    before = sha256(FIXTURE.read_bytes()).hexdigest()
    marker = f"fixture-credential-{uuid4().hex}"
    with tempfile.TemporaryFile(mode="w+", encoding="utf-8") as stderr:
        with patch.dict(os.environ, {"AIM_TEST_CREDENTIAL": marker}):
            async with connection(errlog=stderr) as (session, _):
                normal = await host_call(session, SEARCH, {"query": "AIM-102"})
                done = {"query": "AIM-103", "include_done": True}
                ask = await host_call(session, SEARCH, done)
                approved = await host_call(session, SEARCH, done, approved=True)
                forged = await host_call(session, SEARCH, {**done, "approved": True, "token": marker})
                deletion = {"issue_id": "AIM-102"}
                denied = await host_call(session, "delete_issue", deletion, approved=True)
                direct = await session.call_tool("delete_issue", deletion)
                unknown = await host_call(session, "unknown_operation", {})
                unsafe_name = await session.call_tool(marker, {})
                unsafe_argument = await session.call_tool(SEARCH, {"query": "AIM-102", "token": marker})
        stderr.seek(0)
        server_stderr = stderr.read()
    after = sha256(FIXTURE.read_bytes()).hexdigest()
    verify(normal["sent"] == 1 and normal["decision"] == "allow" and not normal["is_error"], "read allowed")
    verify(ask["sent"] == 0 and ask["result"]["code"] == "APPROVAL_REQUIRED", "unapproved ask stops")
    verify(approved["sent"] == 1 and approved["result"] == {"matches": [
        {"issue_id": "AIM-103", "status": "DONE"},
    ]}, "explicit confirmation outside input")
    verify(forged["sent"] == 0 and forged["result"]["code"] == "INVALID_ARGUMENTS", "reject extra input")
    verify(denied["sent"] == 0 and denied["result"]["code"] == "PERMISSION_DENIED", "host denial")
    verify(direct.isError and direct.structuredContent["code"] == "PERMISSION_DENIED", "server denial")
    verify(unknown["sent"] == 0 and unknown["decision"] == "deny", "deny unknown by default")
    verify(unsafe_name.isError and unsafe_name.structuredContent["code"] == "PERMISSION_DENIED",
           "server rejects arbitrary tool names")
    verify(unsafe_argument.isError and unsafe_argument.structuredContent["code"] == "INVALID_ARGUMENTS",
           "server rejects unknown fields")
    verify(before == after, "fixture unchanged")
    evidence = {
        "allow": normal, "ask": ask, "after_confirmation": approved, "invalid_extra_fields": forged,
        "host_delete": denied,
        "server_delete": {"sent": 1, "is_error": direct.isError, "result": direct.structuredContent},
        "server_unknown_name": unsafe_name.structuredContent,
        "server_extra_field": unsafe_argument.structuredContent,
        "unknown_operation": unknown, "fixture_before_sha256": before, "fixture_after_sha256": after,
    }
    verify(marker not in json.dumps(evidence) and marker not in server_stderr, "credential marker in traces")
    evidence["credential_marker_in_trace_or_server_stderr"] = False
    return evidence


async def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("chapter", choices=["T02", "T03"])
    cli.add_argument("--output", type=Path)
    args = cli.parse_args()
    data = await (architecture() if args.chapter == "T02" else permissions())
    trace = json.dumps(data, indent=2) + "\n"
    if args.output:
        args.output.write_text(trace, encoding="utf-8")
    print(trace, end="")


if __name__ == "__main__":
    asyncio.run(main())
