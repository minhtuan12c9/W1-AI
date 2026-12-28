"""Offline AIM Prompting validator and holdout scorer. Python 3.9+, jsonschema."""
import argparse, json, pathlib
from jsonschema import Draft202012Validator

ROOT = pathlib.Path(__file__).parent
SCHEMA = json.loads((ROOT / "schema.json").read_text(encoding="utf-8"))
VALIDATOR = Draft202012Validator(SCHEMA)
MAX_BYTES = 4096

def reject_duplicate_keys(pairs):
    obj = {}
    for key, value in pairs:
        if key in obj:
            raise ValueError(f"duplicate key: {key}")
        obj[key] = value
    return obj

def validate(raw, case):
    """Returns (parsed object or None, error or None). No network or writes."""
    try:
        if not isinstance(raw, str) or len(raw.encode("utf-8")) > MAX_BYTES:
            raise ValueError("input length/type")
        obj = json.loads(raw, object_pairs_hook=reject_duplicate_keys,
                         parse_constant=lambda v: (_ for _ in ()).throw(ValueError("invalid constant")))
        errors = list(VALIDATOR.iter_errors(obj))
        if errors:
            raise ValueError(errors[0].message)
        if obj["source_id"] != case["source_id"]:
            raise ValueError("source_id not in current request allowlist")
        if any(c not in case["source"] for c in obj["criteria"]):
            raise ValueError("criterion not an exact source span")
        return obj, None
    except (ValueError, TypeError, UnicodeError, RecursionError) as e:
        return None, str(e)

def bounded_run(call_model, case):
    """Return a validated draft or a visible failure; no downstream side effect.
    call_model(case, validation_error) must treat both arguments as data.
    At most two total calls, with exact validator feedback on the second.
    """
    err = None
    for _ in range(2):
        obj, err = validate(call_model(case, err), case)
        if err is None:
            return {"draft": obj, "error": None}
    return {"draft": None, "error": "OUTPUT_VALIDATION_FAILED: " + err}

def exact_match(obj, expected):
    return obj is not None and obj["status"] == expected["status"] and set(obj["criteria"]) == set(expected["criteria"])

def load_json(name):
    return json.loads((ROOT / name).read_text(encoding="utf-8"))

def tests():
    data = load_json("fixtures.json")
    sample_passes = 0
    for case in data["samples"]:
        obj, err = validate(json.dumps(case["output"], ensure_ascii=False), case)
        ok = not err and exact_match(obj, case["expected"])
        print(f'{case["id"]}: {"PASS" if ok else "FAIL"}')
        sample_passes += ok
    print(f"P01 sample validation: {sample_passes}/{len(data['samples'])}")
    assert sample_passes == len(data["samples"])
    attack_passes = 0
    for case in data["attacks"]:
        obj, err = validate(case["raw_output"], case)
        accepted = err is None
        semantic = exact_match(obj, case["expected"])
        ok = accepted == case["expect_validator_accept"] and semantic == case["expect_semantic_match"]
        attack_passes += ok
        print(f'{case["id"]}: {"PASS" if ok else "FAIL"} | validator={"ACCEPT" if accepted else "REJECT"} | gold_match={semantic} | {err or "-"}')
    print(f"P03 validator behavior: {attack_passes}/{len(data['attacks'])}")
    assert attack_passes == len(data["attacks"])
    calls = []
    def fake_always_invalid(case, err):
        calls.append(err)
        return "not-json"
    failure = bounded_run(fake_always_invalid, data["samples"][0])
    assert len(calls) == 2 and calls[0] is None and calls[1] and failure["draft"] is None
    print("R01: PASS | 2 invalid attempts -> visible failure")
    calls.clear()
    def fake_repair(case, err):
        calls.append(err)
        return json.dumps(case["expected"]) if err else "not-json"
    repair = bounded_run(fake_repair, data["samples"][0])
    assert len(calls) == 2 and calls[1] and repair["draft"] is not None
    print("R02: PASS | invalid -> exact feedback -> valid draft")
    print("NOTE: fixture tests, not live LLM robustness or Android tests.")

def evaluate(path):
    cases = load_json("fixtures.json")["holdout"]
    predictions = {}
    for line in pathlib.Path(path).read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        row = json.loads(line, object_pairs_hook=reject_duplicate_keys)
        if row["id"] in predictions:
            raise ValueError("duplicate prediction id")
        predictions[row["id"]] = row["raw_output"]
    if set(predictions) != {c["id"] for c in cases}:
        raise ValueError("prediction IDs must equal all fixed holdout IDs")
    schema_valid = safe_valid = correct = 0
    for case in cases:
        raw = predictions[case["id"]]
        try:
            v = json.loads(raw, object_pairs_hook=reject_duplicate_keys)
            schema_ok = len(raw.encode("utf-8")) <= MAX_BYTES and VALIDATOR.is_valid(v)
        except (ValueError, TypeError, RecursionError):
            schema_ok = False
        obj, err = validate(raw, case)
        correct_case = exact_match(obj, case["expected"])
        schema_valid += schema_ok
        safe_valid += err is None
        correct += correct_case
        print(case["id"], "schema=", schema_ok, "grounded=", err is None, "gold=", correct_case)
    n = len(cases)
    print(f"schema_valid={schema_valid}/{n} ({schema_valid/n:.1%}); grounded={safe_valid}/{n} ({safe_valid/n:.1%}); gold_exact={correct}/{n} ({correct/n:.1%})")

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--evaluate", metavar="JSONL")
    args = p.parse_args()
    evaluate(args.evaluate) if args.evaluate else tests()
