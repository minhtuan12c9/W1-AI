"""Measure reasoning depth on the existing AIM P02 regression set using a local llama-server."""
import argparse
from collections import Counter
from contextlib import closing
from datetime import datetime, timezone
from hashlib import sha256
from http.client import HTTPConnection
import json
from pathlib import Path
from statistics import median
import sys
import time
from xml.sax.saxutils import escape, quoteattr

HERE = Path(__file__).resolve().parent
PROMPTING = HERE.parent
P01 = PROMPTING / "P01-instruction-context"
P02 = PROMPTING / "P02-few-shot"
sys.path.insert(0, str(PROMPTING / "shared"))
from validator import SCHEMA, exact_match, validate

MODES = {"off": False, "on": True}
TARGET = 0.75


def hash_file(path):
    digest = sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def jsonl(path):
    return [json.loads(line) for line in path.read_text(encoding="utf-8").splitlines() if line.strip()]


def route(case):
    return "feature_row" if case["source"].count("|") == 2 else "short_row_or_open_question"


def local_json(port, path, payload=None):
    with closing(HTTPConnection("127.0.0.1", port, timeout=180)) as connection:
        connection.request("POST" if payload is not None else "GET", path,
                           None if payload is None else json.dumps(payload, ensure_ascii=False).encode("utf-8"),
                           {"Content-Type": "application/json"})
        with connection.getresponse() as response:
            if response.status != 200:
                raise RuntimeError(f"llama-server trả HTTP {response.status} tại {path}")
            return json.load(response)


def build_messages(case, system, template, profile):
    if profile == "compact":
        condition = case["source"].rsplit("|", 1)[-1].strip()
        return [{"role": "system", "content": system},
                {"role": "user", "content": f"<condition>{escape(condition)}</condition>"}]

    # Substitute once so data containing a placeholder stays data.
    from string import Template
    normalized = (template.replace('"{{trusted_source_id}}"', "${source_id}")
                  .replace("{{xml_escaped_source_text}}", "${source}")
                  .replace("{{optional_fewshot_examples_block}}", "${unused}"))
    return [
        {"role": "system", "content": system},
        {"role": "user", "content": Template(normalized).substitute(
            source_id=quoteattr(case["source_id"]), source=escape(case["source"]), unused="")},
    ]


def run_case(case, expected, mode, args, system, template):
    # Keep every variable other than enable_thinking fixed across both modes.
    schema = {key: value for key, value in SCHEMA.items() if key not in ("$schema", "allOf")}
    if args.prompt_profile == "compact":
        schema["properties"] = {**schema["properties"], "source_id": {"const": case["source_id"]}}
    payload = {
        "model": args.model, "messages": build_messages(case, system, template, args.prompt_profile),
        "temperature": 0, "seed": 42, "max_tokens": 384, "stream": False,
        "cache_prompt": False,
        "chat_template_kwargs": {"enable_thinking": MODES[mode]},
        "response_format": {"type": "json_schema", "json_schema": {
            "name": "acceptance_criteria", "strict": True,
            "schema": schema,
        }},
    }
    start = time.perf_counter()
    result = local_json(args.port, "/v1/chat/completions", payload)
    elapsed = time.perf_counter() - start
    choice = result["choices"][0]
    message = choice["message"]
    raw = message.get("content") or ""
    # Exclude internal model reasoning from the evidence. Record only field presence.
    native_reasoning = bool(message.get("reasoning_content"))
    parsed, error = validate(raw, case)
    return {
        "id": case["id"], "route": route(case), "mode": mode,
        "validated": error is None, "exact": exact_match(parsed, expected),
        "error": "OUTPUT_VALIDATION_FAILED" if error else None, "answer": parsed, "finish_reason": choice.get("finish_reason"),
        "reasoning_field_present": native_reasoning, "completion_tokens": result["usage"]["completion_tokens"],
        "seconds": round(elapsed, 3),
    }


def safe_output(row, audit=False):
    if not row["validated"]:
        return {"status": "VALIDATION_FAILED"}
    if not audit:
        return row["answer"]
    route_fact = ("đầu vào có ba cột" if row["route"] == "feature_row"
                  else "đầu vào không theo mẫu ba cột")
    facts = (f"Ca {row['id']}. Tuyến {row['route']} vì {route_fact}. Chế độ {row['mode']}. "
             f"Validator đã chấp nhận ID nguồn {row['answer']['source_id']}, "
             f"trạng thái {row['answer']['status']} và {len(row['answer']['criteria'])} trích đoạn.")
    body = json.dumps(row["answer"], ensure_ascii=False)
    return f"<thinking>{escape(facts)}</thinking>\n<answer>{escape(body)}</answer>"


def write_report(path, result):
    rows = result["cases"]
    compact = result["prompt_profile"] == "compact"
    modes = result["routes"]
    lines = [
        "# PE07–PE08 — So sánh mức suy luận theo route", "",
        f"**Lần chạy** {result['utc']} · **Model** {result['model']} · **Runtime** {result['server_version']}.",
        "",
        "Dùng 10 ca hồi quy cố định H01–H10 từ P02. Chia route theo cấu trúc input trước khi chấm, không dùng đáp án để định tuyến. "
        "Mỗi ca chạy một lần với thinking tắt và một lần với thinking bật. Giữ nguyên prompt, model, schema, seed, nhiệt độ và giới hạn đầu ra. "
        "Đây là so sánh trong cùng runtime, không quy đổi sang các mức effort của Claude. Tập P02 đã dùng trong quá trình phát triển.",
        "",
        ("Lượt hồi quy với prompt ngắn. Host lấy cột điều kiện cuối nếu nguồn dạng bảng và ghim ID nguồn đã biết vào schema. "
         "[Kết quả lượt gốc](baseline-evidence.md)" if compact else "Lượt dùng template và ví dụ gốc."),
        "", "## Chọn mức theo route",
        "",
        "Trước khi chạy, ngưỡng chấp nhận của demo được đặt ở 100% đầu ra qua validator và ít nhất 75% khớp đáp án trong mỗi tuyến. "
        "Ưu tiên mức tắt nếu đạt ngưỡng, sau đó mới xét mức bật. Nếu cả hai không đạt, chuyển cho người duyệt. "
        "Khớp đáp án được tính bằng trạng thái và tập tiêu chí. Validator đã kiểm riêng ID, schema và các đoạn nguyên văn.",
        "",
        "| Route | Mức | Qua validator | Khớp đáp án | Token sinh trung vị | Giây trung vị | Chọn |",
        "|---|---|---:|---:|---:|---:|---|",
    ]
    for name, group in modes.items():
        for mode, m in group["metrics"].items():
            lines.append(f"| {name} | {mode} | {m['valid']}/{m['n']} | {m['exact']}/{m['n']} | {m['tokens']} | {m['seconds']} | {'✓' if group['selected'] == mode else ''} |")
        if group["selected"] is None:
            lines.append(f"| {name} | Chuyển người duyệt | | | | | Không mức nào đạt ngưỡng |")
    counts = Counter((row["mode"], row["reasoning_field_present"]) for row in rows)
    lines.extend([
        "",
        f"Trường reasoning riêng xuất hiện ở {counts['off', True]}/10 ca mức tắt và {counts['on', True]}/10 ca mức bật. "
        "Token là số token sinh do server báo. Thời gian là thời gian gọi loopback trên máy chạy benchmark, gồm cả xử lý prompt.",
        "", "## Trace kiểm toán PE07", "",
        "Luồng thường trả JSON đã validate. Chỉ khi yêu cầu audit, phần host bọc bản ghi ngắn có thể kiểm chứng trong `<thinking>` và JSON trong `<answer>`. "
        "Bản ghi chứa mã ca, route, cấu hình và quyết định validator. Nó là dấu vết quyết định của hệ thống. Chuỗi suy luận nội bộ của model không được lưu hoặc hiển thị.",
        "", f"Ca minh họa đã chạy là {result['audit']['id']} ở mức {result['audit']['mode']}.", "",
        "**Đầu ra thường**", "", "```json",
        json.dumps(result["audit"]["normal"], ensure_ascii=False), "```", "",
        "**Khi bật audit**", "", "```xml", result["audit"]["tagged"], "```", "",
        "## Kết quả từng ca", "",
        "| Ca | Route | Mức | Validator | Khớp đáp án | Token | Giây | Dừng |",
        "|---|---|---|---|---|---:|---:|---|",
    ])
    for row in rows:
        lines.append(f"| {row['id']} | {row['route']} | {row['mode']} | {'Đạt' if row['validated'] else 'Lỗi'} | {'Có' if row['exact'] else 'Không'} | {row['completion_tokens']} | {row['seconds']} | {row['finish_reason']} |")
    lines.extend([
        "", "Xem [kết quả JSON](results.json) để đối chiếu đầu ra đã qua validator, cài đặt và SHA-256. "
        "[Hướng dẫn chạy lại](README.md) · [PE07 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t07) · "
        "[PE08 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t08)", "",
    ])
    path.write_text("\n".join(lines), encoding="utf-8", newline="\n")


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--port", type=int, default=18147)
    cli.add_argument("--model", default="qwen3-0.6b-pe")
    cli.add_argument("--model-file", required=True, type=Path)
    cli.add_argument("--server-version", required=True)
    cli.add_argument("--prompt-profile", choices=["original", "compact"], default="original")
    cli.add_argument("--output", type=Path, default=HERE)
    args = cli.parse_args()

    inputs = P02 / "holdout_inputs.jsonl"
    gold = P02 / "holdout_gold.jsonl"
    cases = jsonl(inputs)
    expected = {row["id"]: row["expected"] for row in jsonl(gold)}
    if len(cases) != 10 or len(expected) != 10 or {x["id"] for x in cases} != expected.keys():
        raise ValueError("Bộ ca và đáp án P02 không khớp.")
    models = local_json(args.port, "/v1/models")
    if len(models["data"]) != 1 or models["data"][0]["id"] != args.model:
        raise ValueError("llama-server chưa chạy đúng model alias đã chọn.")
    template_file = P01 / "user_template.txt"
    system_file = P01 / "system_prompt.txt"
    examples_file = P02 / "fewshot_examples.txt"
    template = template_file.read_text(encoding="utf-8")
    system = (system_file.read_text(encoding="utf-8") +
              "\nCác ví dụ cố định dưới đây chỉ minh họa cách trích.\n" + examples_file.read_text(encoding="utf-8"))
    prompt_files = (template_file, system_file, examples_file)
    if args.prompt_profile == "compact":
        compact_file = HERE / "compact_prompt.txt"
        system = compact_file.read_text(encoding="utf-8")
        prompt_files = (compact_file,)
    rows = []
    for index, case in enumerate(cases):
        order = tuple(MODES) if index % 2 == 0 else tuple(reversed(MODES))
        for mode in order:
            row = run_case(case, expected[case["id"]], mode, args, system, template)
            rows.append(row)
            print(row["id"], row["route"], mode, row["validated"], row["exact"], row["seconds"],
                  row["finish_reason"], row["reasoning_field_present"], flush=True)
    if any(row["reasoning_field_present"] for row in rows if row["mode"] == "off") or not any(
            row["reasoning_field_present"] for row in rows if row["mode"] == "on"):
        raise RuntimeError("Server không thể hiện rõ sự khác biệt giữa hai mức reasoning.")
    routes = {}
    for name in dict.fromkeys(route(case) for case in cases):
        metrics = {}
        for mode in MODES:
            subset = [row for row in rows if row["route"] == name and row["mode"] == mode]
            metrics[mode] = {"n": len(subset), "valid": sum(x["validated"] for x in subset),
                             "exact": sum(x["exact"] for x in subset),
                             "tokens": median(x["completion_tokens"] for x in subset),
                             "seconds": round(median(x["seconds"] for x in subset), 3)}
        selected = next((mode for mode, m in metrics.items()
                         if m["valid"] == m["n"] and m["exact"] / m["n"] >= TARGET), None)
        routes[name] = {"selected": selected, "metrics": metrics}
    # Prefer the open-question example, with a validated edge case as fallback.
    audit = next(row for row in sorted(rows, key=lambda row: (
        row["id"] != "H10", not row["exact"], row["route"] == "feature_row",
        row["mode"] != routes[row["route"]]["selected"],
    )) if row["validated"])
    result = {
        "utc": datetime.now(timezone.utc).isoformat(), "model": args.model_file.name,
        "model_sha256": hash_file(args.model_file), "server_version": args.server_version,
        "input_hashes": {p.name: hash_file(p) for p in (inputs, gold, *prompt_files)},
        "prompt_profile": args.prompt_profile,
        "temperature": 0, "seed": 42, "max_tokens": 384, "minimum_exact": TARGET, "routes": routes,
        "cases": rows, "audit": {"id": audit["id"], "mode": audit["mode"], "normal": safe_output(audit),
                                 "tagged": safe_output(audit, audit=True)},
    }
    args.output.mkdir(parents=True, exist_ok=True)
    (args.output / "results.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    write_report(args.output / "evidence.md", result)


if __name__ == "__main__":
    main()
