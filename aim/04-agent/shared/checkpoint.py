"""Resume a fixed two-file refactor across independent Python processes."""

import argparse
import json
from pathlib import Path
from tempfile import NamedTemporaryFile

GOAL = "Rename ledger draft to pending entry in two synthetic docs."
PLAN = ("api.txt", "usage.txt")
OLD, NEW = "ledger draft", "pending entry"


def write_atomic(path, text):
    with NamedTemporaryFile(mode="w", encoding="utf-8", newline="\n", delete=False, dir=path.parent) as handle:
        handle.write(text)
        temporary = Path(handle.name)
    temporary.replace(path)


def step(workspace, count):
    state_path = workspace / "state.json"
    if state_path.exists():
        state = json.loads(state_path.read_text(encoding="utf-8"))
        if (state["goal"] != GOAL or state["plan"] != list(PLAN)
                or state["verified"] != list(PLAN[:len(state["verified"])])):
            raise ValueError("Incompatible checkpoint")
    else:
        state = {"goal": GOAL, "plan": list(PLAN), "verified": [],
                 "decision": f"Replace {OLD} with {NEW}.", "next": PLAN[0]}
        write_atomic(state_path, json.dumps(state, indent=2) + "\n")
    previous = list(state["verified"])
    for filename in previous:
        if NEW not in (workspace / filename).read_text(encoding="utf-8"):
            raise ValueError(f"Checkpoint evidence changed for {filename}")
    for filename in PLAN[len(previous):len(previous) + count]:
        file = workspace / filename
        contents = file.read_text(encoding="utf-8")
        if OLD in contents:
            write_atomic(file, contents.replace(OLD, NEW))
        if NEW not in file.read_text(encoding="utf-8"):
            raise ValueError(f"Cannot verify {filename}")
        state["verified"].append(filename)
        state["next"] = next(iter(PLAN[len(state["verified"]):]), None)
        write_atomic(state_path, json.dumps(state, indent=2) + "\n")
    return {"loaded_verified": previous, "state": state}


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("workspace", type=Path)
    cli.add_argument("--steps", type=int, choices=(1, 2), default=1)
    args = cli.parse_args()
    print(json.dumps(step(args.workspace, args.steps)))
