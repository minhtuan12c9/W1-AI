"""SDK client and demo host. Approval comes from outside tool arguments."""

from contextlib import asynccontextmanager
from datetime import timedelta
import os
import sys

from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client

from contract import HERE, MAX_MATCHES, VALIDATOR, error, host_decision


@asynccontextmanager
async def connection(*, errlog=sys.stderr):
    env = {key: os.environ[key] for key in ("PYTHONPATH", "PYTHONDONTWRITEBYTECODE") if key in os.environ}
    parameters = StdioServerParameters(command=sys.executable, args=[str(HERE / "server.py")], env=env)
    async with stdio_client(parameters, errlog=errlog) as (reader, writer):
        async with ClientSession(reader, writer, read_timeout_seconds=timedelta(seconds=10)) as session:
            initialization = await session.initialize()
            yield session, initialization


async def host_call(session, name, arguments, *, approved=False):
    """One request at most. Return an observation and an auditable decision."""
    if host_decision(name, {}) == "deny":
        return {"decision": "deny", "sent": 0, "is_error": True,
                "result": error("PERMISSION_DENIED", "Read-only host policy.")}
    if not VALIDATOR.is_valid(arguments):
        return {"decision": "reject", "sent": 0, "is_error": True,
                "result": error("INVALID_ARGUMENTS", f"Send query, optional boolean include_done and optional limit 1–{MAX_MATCHES}.")}
    decision = host_decision(name, arguments)
    if decision == "ask" and approved is not True:
        return {"decision": "ask", "sent": 0, "is_error": True,
                "result": error("APPROVAL_REQUIRED", "A human must confirm inclusion of completed issues.")}
    observation = await session.call_tool(name, arguments)
    return {"decision": decision, "sent": 1, "is_error": observation.isError,
            "result": observation.structuredContent}
