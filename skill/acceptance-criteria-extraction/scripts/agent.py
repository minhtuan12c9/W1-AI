"""Reference local agent harness, NOT an LLM or native host activation test."""
import argparse
import json
from pathlib import Path
import re
import subprocess
import sys
import unicodedata

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts" / "extract.py"


def norm(s):
    return "".join(c for c in unicodedata.normalize("NFD", s.lower()) if unicodedata.category(c) != "Mn").replace("đ", "d")


def discover():
    # Read only the frontmatter, not instructions, before routing.
    with (ROOT / "SKILL.md").open(encoding="utf-8") as f:
        assert f.readline().strip() == "---"
        lines = []
        for line in f:
            if line.strip() == "---":
                break
            lines.append(line)
    fields = dict(line.strip().split(": ", 1) for line in lines if ": " in line)
    return fields


def route(prompt, metadata):
    """Explicit deterministic proxy for host semantic routing; no LLM claims."""
    p = norm(prompt)
    desc = norm(metadata["description"])
    phrases = ("acceptance criteria", "tieu chi nghiem thu", "dieu kien nghiem thu")
    target = any(x in p and x in desc for x in phrases)
    action = bool(re.search(r"\b(trich|extract|chuyen|turn|tach|rut|tim)\b", p))
    exclusions = bool(re.search(r"^(explain|define|giai thich)\b|\b(la gi|viet moi|draft new|invent|tao moi)\b", p))
    return target and action and not exclusions


def call(mode, payload):
    result = subprocess.run([sys.executable, str(SCRIPT), mode],
                            input=json.dumps(payload, ensure_ascii=False), text=True,
                            capture_output=True, timeout=5, check=False)
    return json.loads(result.stdout), result.returncode


def baseline(case):
    """No-skill generic last-column summarizer: keeps entire condition as one span."""
    source = case.get("source", "")
    if not source or not case.get("source_id"):
        return {"error": "MISSING_SOURCE"}
    last = source.split("|")[-1].strip()
    return {"source_id": case["source_id"], "status": "EXTRACTED", "criteria": [last]}


def run(prompt, case, bad_first=False, trace=lambda _: None):
    md = discover()
    trace("TIER 1 metadata: " + md["name"] + " (description only for routing)")
    if not route(prompt, md):
        trace("SKILL NOT ACTIVATED")
        return {"error": "NOT_ACTIVATED"}
    trace("SKILL ACTIVATED: " + md["name"])
    body = (ROOT / "SKILL.md").read_text(encoding="utf-8")
    assert "3 total validation rounds" in body
    trace("TIER 2 loaded SKILL.md")
    (ROOT / "references" / "contract.md").read_text(encoding="utf-8")
    (ROOT / "assets" / "output.json").read_text(encoding="utf-8")
    trace("TIER 3 loaded contract.md and output.json on demand")
    draft, code = call("extract", case)
    trace("TOOL extract.py extract -> " + ("OK" if code == 0 else draft.get("error", "ERROR")))
    if code:
        return draft
    candidate = "not-json" if bad_first else json.dumps(draft, ensure_ascii=False)
    for attempt in range(1, 4):
        obj, code = call("validate", {**case, "candidate": candidate})
        trace(f"TOOL validate round {attempt}/3 -> " + ("OK" if code == 0 else obj.get("error", "ERROR")))
        if code == 0:
            return obj
        if attempt == 3:
            break
        repaired = json.dumps(draft, ensure_ascii=False)
        if repaired == candidate:
            break  # never retry unchanged input
        trace("FIX using original trusted fragment; candidate changed")
        candidate = repaired
    return {"error": "OUTPUT_VALIDATION_FAILED"}


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--demo", action="store_true")
    args = p.parse_args()
    if args.demo:
        print("REFERENCE AGENT DEMO | synthetic fixture | deterministic, not native LLM")
        case = {"source_id": "F04", "source": "Parser | MUST | Test fixture; không đoán số tiền mơ hồ"}
        print("User: Trích acceptance criteria từ fragment F04")
        print("Test deliberately supplies malformed first candidate to exercise repair.")
        result = run("Trích acceptance criteria từ fragment F04", case, bad_first=True, trace=print)
        print("RESULT:", json.dumps(result, ensure_ascii=False))
        assert result == {"source_id":"F04","status":"EXTRACTED","criteria":["Test fixture","không đoán số tiền mơ hồ"]}
    else:
        p.error("use --demo or import run()")
