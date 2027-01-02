"""Run two independent model subprocesses in separate Git worktrees."""

import argparse
from concurrent.futures import ThreadPoolExecutor
import json
from pathlib import Path
import subprocess
import sys
from time import monotonic

ROOT = Path(__file__).resolve().parents[2]
WORKER = ROOT / "04-agent/shared/worker.py"


def run(role, worktree, port):
    output = Path("aim/05-multi-agent/M01") / f"{role}-session.json"
    branch = subprocess.check_output(["git", "-c", f"safe.directory={worktree.as_posix()}",
                                      "branch", "--show-current"], cwd=worktree, text=True).strip()
    if branch != f"aim-agent-{role}":
        raise ValueError(f"Unexpected branch {branch}")
    start = monotonic()
    subprocess.run([sys.executable, str(WORKER), role, "--port", str(port), "--output", str(output)],
                   cwd=worktree, timeout=45, check=True)
    end = monotonic()
    session = json.loads((worktree / output).read_text(encoding="utf-8"))
    return {"branch": branch, "file": output.as_posix(), "start": start, "end": end, "session": session}


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("unit_worktree", type=Path)
    cli.add_argument("build_worktree", type=Path)
    cli.add_argument("--port", type=int, default=18153)
    cli.add_argument("--output", type=Path, required=True)
    args = cli.parse_args()
    if args.unit_worktree.resolve() == args.build_worktree.resolve():
        raise ValueError("Select two distinct Git worktrees")
    start = monotonic()
    with ThreadPoolExecutor(max_workers=2) as pool:
        unit = pool.submit(run, "unit", args.unit_worktree, args.port)
        build = pool.submit(run, "build", args.build_worktree, args.port)
        sessions = [unit.result(), build.result()]
    overlap = min(s["end"] for s in sessions) - max(s["start"] for s in sessions)
    assert overlap > 0
    assert {s["session"]["result"]["diagnosis"] for s in sessions} == {"duplicate_transaction", "missing_namespace"}
    for session in sessions:
        session["start_offset_ms"] = round((session.pop("start") - start)*1000, 3)
        session["end_offset_ms"] = round((session.pop("end") - start)*1000, 3)
        del session["session"]
    result = {"sessions": sessions, "overlap_ms": round(overlap*1000, 3),
              "isolated_outputs": True, "integrated_categories": ["duplicate_transaction", "missing_namespace"]}
    args.output.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
