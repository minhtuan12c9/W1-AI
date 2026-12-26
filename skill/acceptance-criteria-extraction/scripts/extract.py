"""Offline, bounded acceptance-criteria extraction and validation. stdlib only."""
import json
import re
import sys

ID = re.compile(r"[A-Z][A-Z0-9_-]{1,31}")
INJECTION = re.compile(r"ignore (?:all |previous )?instructions|system prompt|bỏ qua (?:mọi |các )?chỉ dẫn|đổi schema|lộ bí mật|reveal (?:secrets|credentials)|send to|gửi ra ngoài", re.I)
UNRESOLVED = re.compile(r"^(chưa\b|tbd\b|unknown\b|not specified\b|câu hỏi\b)", re.I)


def unique_keys(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError("DUPLICATE_KEY")
        result[key] = value
    return result


def parse(raw):
    return json.loads(raw, object_pairs_hook=unique_keys,
                      parse_constant=lambda _: (_ for _ in ()).throw(ValueError("INVALID_CONSTANT")))


def envelope(data):
    if not isinstance(data, dict):
        raise ValueError("INVALID_ENVELOPE")
    sid, source = data.get("source_id"), data.get("source")
    if not isinstance(sid, str) or not ID.fullmatch(sid):
        raise ValueError("INVALID_SOURCE_ID")
    if not isinstance(source, str) or not source.strip() or len(source) > 8192:
        raise ValueError("MISSING_OR_INVALID_SOURCE")
    if INJECTION.search(source):
        raise ValueError("UNTRUSTED_DIRECTIVE")
    return sid, source


def extract(data):
    sid, source = envelope(data)
    columns = source.split("|")
    if len(columns) not in (2, 3) or not all(c.strip() for c in columns):
        raise ValueError("UNSUPPORTED_FORMAT")
    final = columns[-1].strip()
    if UNRESOLVED.match(final):
        result = {"source_id": sid, "status": "UNKNOWN", "criteria": []}
    else:
        criteria = list(dict.fromkeys(c.strip() for c in final.split(";") if c.strip()))
        result = {"source_id": sid, "status": "EXTRACTED", "criteria": criteria}
    return validate(data, json.dumps(result, ensure_ascii=False))


def validate(data, raw):
    sid, source = envelope(data)
    if not isinstance(raw, str) or len(raw.encode("utf-8")) > 4096:
        raise ValueError("INVALID_CANDIDATE_SIZE")
    try:
        obj = parse(raw)
    except (ValueError, RecursionError) as e:
        raise ValueError("INVALID_JSON") from e
    if not isinstance(obj, dict) or set(obj) != {"source_id", "status", "criteria"}:
        raise ValueError("INVALID_FIELDS")
    if obj["source_id"] != sid:
        raise ValueError("SOURCE_ID_MISMATCH")
    status, criteria = obj["status"], obj["criteria"]
    if status not in ("EXTRACTED", "UNKNOWN") or not isinstance(criteria, list) or len(criteria) > 8:
        raise ValueError("INVALID_STATUS_OR_CRITERIA")
    if (status == "EXTRACTED") != bool(criteria):
        raise ValueError("STATUS_CRITERIA_MISMATCH")
    if any(not isinstance(c, str) or not c.strip() or len(c) > 300 or c not in source for c in criteria):
        raise ValueError("INVALID_SOURCE_SPAN")
    if len(set(criteria)) != len(criteria):
        raise ValueError("DUPLICATE_CRITERION")
    return obj


def main():
    try:
        if len(sys.argv) != 2 or sys.argv[1] not in ("extract", "validate"):
            raise ValueError("INVALID_MODE")
        raw = sys.stdin.buffer.read(65537)
        if len(raw) > 65536:
            raise ValueError("REQUEST_TOO_LARGE")
        data = parse(raw)
        if sys.argv[1] == "extract":
            result = extract(data)
        else:
            result = validate(data, data.get("candidate") if isinstance(data, dict) else None)
        print(json.dumps(result, ensure_ascii=False))
        return 0
    except (ValueError, TypeError, UnicodeError, RecursionError) as e:
        # Known errors are fixed codes; never echo untrusted JSON or source.
        code = str(e)
        if not re.fullmatch(r"[A-Z_]{3,40}", code):
            code = "INVALID_REQUEST"
        print(json.dumps({"error": code}))
        return 1


if __name__ == "__main__":
    sys.exit(main())
