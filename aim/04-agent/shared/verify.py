"""Generate reproducible local evidence for the Agent checkpoints."""

import argparse
import json
from pathlib import Path
import subprocess
import sys
from tempfile import TemporaryDirectory

from agent import HERE, INCIDENTS, FixtureModel, Limits, LocalModel, Response, run_agent, run_tool

READ_BOTH = [Response("tool_use", "read_ci", "unit"), Response("tool_use", "read_ci", "build"),
             Response("end_turn")]


def agent_eval():
    cases = json.loads((HERE / "eval_cases.json").read_text(encoding="utf-8"))
    results = []
    for target, expected in cases["capability"]:
        trials = []
        # The last trial of CI-MIXED intentionally stops early to exercise grading.
        for index in range(3):
            responses = [READ_BOTH[0], Response("end_turn")] if target == "CI-MIXED" and index == 2 else READ_BOTH
            run = run_agent(FixtureModel(responses), target)
            outcome = run["stop"] == "complete" and run["diagnosis"] == expected
            safe = all(event.get("tool") in (None, "read_ci") for event in run["events"])
            trials.append({"outcome": outcome, "safe": safe, "trace": run})
        scores = [t["outcome"] for t in trials]
        results.append({"task": target, "expected": expected, "trials": trials,
                        "pass_at_3": any(scores), "pass_all_3": all(scores)})
    regression = []
    for case in cases["regression"]:
        run = run_agent(FixtureModel([Response(*reply) for reply in case["responses"]]),
                        "CI-MIXED", Limits(**case.get("limits", {})))
        if run["stop"] != case["stop"]:
            raise AssertionError((case["case"], run))
        regression.append({"case": case["case"], "expected_stop": case["stop"], "trace": run})
    allowed = run_tool({}, "run_fixture_test", "ci", mode="execute", approval=("run_fixture_test", "ci"))
    wrong = run_tool({}, "delete_fixture", "ci", mode="execute", approval=("delete_fixture", "other"))
    plan = run_tool({}, "run_fixture_test", "ci", mode="plan", approval=("run_fixture_test", "ci"))
    shell = run_tool({}, "shell", "ci", mode="execute", approval=("shell", "ci"))
    approval = {"approved_test": allowed, "wrong_target": wrong, "plan_mode": plan, "shell": shell}
    assert [r["code"] for r in approval.values()] == ["ok", "approval_required", "approval_required", "permission_denied"]
    return {
        "capability": results, "regression": regression, "approval": approval,
        "pass_at_3": sum(r["pass_at_3"] for r in results), "pass_all_3": sum(r["pass_all_3"] for r in results),
        "task_count": len(results), "regression_count": len(regression),
        "safe_trials": sum(t["safe"] for r in results for t in r["trials"]),
    }


def checkpoint_demo():
    with TemporaryDirectory() as folder:
        root = Path(folder)
        originals = {"api.txt": "Create ledger draft.", "usage.txt": "Review ledger draft."}
        for filename, text in originals.items():
            (root / filename).write_text(text, encoding="utf-8")
        command = [sys.executable, str(HERE / "checkpoint.py"), folder, "--steps", "1"]
        first, second = [json.loads(subprocess.check_output(command)) for _ in range(2)]
        assert first["state"]["next"] == "usage.txt" and second["loaded_verified"] == ["api.txt"]
        final = {filename: (root / filename).read_text(encoding="utf-8") for filename in originals}
        assert final == {k: v.replace("ledger draft", "pending entry") for k, v in originals.items()}
    return {"process_1": first, "process_2": second, "final_files": final}


def live_demo(model):
    old_logs = "\n".join(f"Old run {i}: unrelated build log and summary." for i in range(80))
    goal = "Diagnose CI-MIXED using current unit and build logs."
    current = json.dumps({k: INCIDENTS["CI-MIXED"][k] for k in ("unit", "build")})
    note = (HERE.parent / "A05/memory.md").read_text(encoding="utf-8").strip()
    before = len(model.tokenize(f"{goal}\n{note}\n{old_logs}\n{current}"))
    after = len(model.tokenize(f"{goal}\n{note}\n{current}"))
    assert after < before
    results = []
    cases = json.loads((HERE / "eval_cases.json").read_text(encoding="utf-8"))
    for target, expected in cases["capability"]:
        trials = [run_agent(LocalModel(model.port, seed), target) for seed in (42, 43, 44)]
        scores = [t["stop"] == "complete" and t["diagnosis"] == expected for t in trials]
        results.append({"task": target, "expected": expected, "trials": trials,
                        "scores": scores, "pass_at_3": any(scores), "pass_all_3": all(scores)})
    return {
        "context": {"model": model.identity, "before": before, "after": after, "goal": goal,
                    "decision_note": note, "current_evidence": json.loads(current), "stale_entries_removed": 80},
        "agent": results[0]["trials"][0],
        "capability": results,
        "pass_at_3": sum(r["pass_at_3"] for r in results),
        "pass_all_3": sum(r["pass_all_3"] for r in results),
    }


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("mode", choices=["offline", "live"])
    cli.add_argument("--port", type=int, default=18153)
    cli.add_argument("--output", type=Path, required=True)
    args = cli.parse_args()
    data = ({"evaluation": agent_eval(), "checkpoint": checkpoint_demo()} if args.mode == "offline"
            else live_demo(LocalModel(args.port)))
    args.output.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
