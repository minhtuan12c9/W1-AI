"""Isolated local model call for one delegated CI task."""

import argparse
import json
from pathlib import Path
from time import monotonic

from agent import HERE, INCIDENTS, LOG_FIELDS, LocalModel, classify

BRIEFS = HERE.parents[1] / "05-multi-agent" / "M02" / "briefs.json"


def solve(model, role):
    brief = json.loads(BRIEFS.read_text(encoding="utf-8"))[role]
    evidence = INCIDENTS["CI-MIXED"][role]
    start = monotonic()
    instruction = (
        f'{brief["goal"]} Categories: duplicate_transaction means duplicate transactions; '
        f'missing_namespace means Android namespace missing; insufficient_evidence if no failure. '
        f'Input: {evidence} Return only the category.'
    )
    grammar = 'root ::= "duplicate_transaction" | "missing_namespace" | "insufficient_evidence"'
    diagnosis, input_tokens, output_tokens, stop = model.complete(instruction, grammar, 1600, 35)
    if stop == "limit" or diagnosis != classify([evidence]):
        raise ValueError(f"Invalid worker result for {role}")
    return {"worker": role, "brief": brief, "model": model.identity,
            "result": {"diagnosis": diagnosis, "evidence_ref": brief["input"], "evidence": evidence},
            "input_tokens": input_tokens, "output_tokens": output_tokens,
            "latency_ms": round((monotonic() - start) * 1000, 3), "stop": stop}


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("role", choices=LOG_FIELDS)
    cli.add_argument("--port", type=int, default=18153)
    cli.add_argument("--output", type=Path, required=True)
    args = cli.parse_args()
    args.output.write_text(json.dumps(solve(LocalModel(args.port), args.role), indent=2) + "\n", encoding="utf-8")
