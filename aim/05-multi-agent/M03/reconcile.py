"""Decide a real behavioural disagreement by testing two synthetic API proposals."""

import json


def omit_unknown(issue, status):
    return {"issue_id": issue, **({"status": status} if status else {})}


def explicit_unknown(issue, status):
    return {"issue_id": issue, "status": status or "UNKNOWN"}


def reconcile():
    cases = [("AIM-101", "OPEN", {"issue_id": "AIM-101", "status": "OPEN"}),
             ("AIM-999", None, {"issue_id": "AIM-999", "status": "UNKNOWN"})]
    proposals = {"omit_status": omit_unknown, "emit_UNKNOWN": explicit_unknown}
    results = {}
    for name, implement in proposals.items():
        observed = [implement(issue, status) for issue, status, _ in cases]
        passed = [value == expected for value, (_, _, expected) in zip(observed, cases, strict=True)]
        results[name] = {"outputs": observed, "passed": passed}
    accepted = [name for name, result in results.items() if all(result["passed"])]
    assert len(accepted) == 1
    winner = accepted[0]
    assert all(proposals[winner](issue, status) == expected for issue, status, expected in cases)
    return {"integration_owner": "maintainer", "conflict": "unknown status representation",
            "contract": "status field required, missing evidence maps to UNKNOWN",
            "results": results, "decision": winner, "post_integration_pass": True}


if __name__ == "__main__":
    print(json.dumps(reconcile(), indent=2))
