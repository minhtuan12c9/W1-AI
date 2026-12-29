# T01 — Tool schemas và log kiểm thử

[Định nghĩa tool và host](tool.py) · [Fixture issue](issues.json) · [Test host](test_tool.py) · [Tóm tắt](summary.md)

## Đối chiếu tiêu chí AIM

| Tiêu chí | Cách thực hiện | Bằng chứng |
|---|---|---|
| Mô tả tool rõ, input được validate theo schema | `get_issue_status` tra trạng thái một issue có mã được nêu rõ. Host chỉ cho phép tên tool này, phân tích JSON rồi chạy Draft 2020-12 validator trước khi đọc fixture. Schema yêu cầu đúng một trường `issue_id` kiểu chuỗi theo mẫu `AIM-101`. | [Schema và validation](tool.py), [ca gọi đúng](#lời-gọi-đúng) |
| Lỗi có `is_error` và lý do để model sửa | Host trả `tool_result` theo đúng ID lời gọi. Đối số số nguyên trả `INVALID_ARGUMENTS`, kèm hướng chuyển sang chuỗi đúng định dạng. | [Ca lỗi và gọi lại đã sửa](#lời-gọi-lỗi-và-lần-sửa) |

### Lời gọi đúng

Ở ca S01, model Qwen3 đề xuất `get_issue_status` với `{"issue_id":"AIM-101"}`. llama.cpp trả `finish_reason=tool_calls`. Host đọc fixture một lần và ghi kết quả sau.

```json
{
  "type": "tool_result",
  "tool_use_id": "Nbwb6OmZrUSawWpV99wsC1FcMcTBZNFN",
  "is_error": false,
  "content": "{\"issue_id\": \"AIM-101\", \"status\": \"IN_PROGRESS\"}"
}
```

Host gửi lại observation qua message `role: tool` với cùng ID. Model kết thúc với câu “The current status of AIM-101 is IN_PROGRESS.” [Log model từng ca](live-trace.jsonl)

### Lời gọi lỗi và lần sửa

Script offline đưa lời gọi có `{"issue_id":101}` qua đúng host dùng khi chạy model. Host ghi `fixture_reads=0` và trả:

```json
{
  "type": "tool_result",
  "tool_use_id": "fixture_bad",
  "is_error": true,
  "content": "{\"code\": \"INVALID_ARGUMENTS\", \"reason\": \"Pass an object with issue_id as a string, for example AIM-101.\"}"
}
```

Lời gọi tiếp theo trong script dùng ID `fixture_fixed` và đối số `{"issue_id":"AIM-101"}`, đọc fixture một lần rồi trả `IN_PROGRESS`. Ca S06 từ model thật gửi đúng schema với `AIM-999`, đọc fixture một lần và nhận `ISSUE_NOT_FOUND`. Điều này phân biệt lỗi input với trường hợp mã hợp lệ nhưng không có dữ liệu. [Log offline](fixture-trace.jsonl) · [Log model](live-trace.jsonl)

## Kết quả kiểm thử

- **Host offline — 12/12 test pass.** Bao gồm sai kiểu, thiếu field, field thừa, sai định dạng, JSON lỗi hoặc có key trùng, tên tool lạ, mã không tồn tại, gọi trùng, hết ngân sách, lỗi đọc, batch ghép đúng ID và phản hồi bị cắt. Test kiểm số lần đọc fixture và xác nhận dữ liệu tùy ý từ input hoặc exception không bị phản chiếu trong lỗi.
- **Model local — 12 ca có nhãn tiếng Anh và tiếng Việt.** Sáu ca cần tra cứu với ID cụ thể, sáu ca phải bỏ qua tool vì thiếu ID, yêu cầu ghi, yêu cầu liệt kê hoặc câu hỏi thông thường. Cùng bộ ca được dùng khi sửa prompt nên kết quả là hồi quy trên tập nhỏ, chưa đo khả năng tổng quát.

| Lượt | Chọn tool đúng trên toàn bộ ca | Đối số qua schema trong các lời gọi model đề xuất | ID khớp nhãn trên các ca cần tool |
|---|---:|---:|---:|
| Chỉ dẫn gốc | 10/12 | 4/4 | 4/6 |
| Chỉ dẫn rõ thời điểm phải gọi tool | 12/12 | 6/6 | 6/6 |

Lượt gốc bỏ sót S01 và S06. Chọn đúng nghĩa là phát đúng một lời gọi `get_issue_status` khi có nhãn ID, hoặc không gọi khi ca không cần tool. Mã chưa tồn tại vẫn có thể khớp nhãn và qua schema. Độ đúng của chọn tool và tham số là hai phép đo riêng. Trang AIM chưa nêu ngưỡng số cho cả module.

## Chạy lại

Chạy từ thư mục gốc repo với Python 3.11.

```powershell
python -m pip install -r aim/03-tool-mcp/T01/requirements.txt
python -X utf8 -m unittest discover -s aim/03-tool-mcp/T01 -v
python -X utf8 aim/03-tool-mcp/T01/evaluate.py
```

Minh chứng LLM ghi bằng Windows CPU, [llama.cpp b13792](https://github.com/ggml-org/llama.cpp/releases/tag/b13792) và [Qwen3-0.6B-Q8_0](https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/tree/23749fefcc72300e3a2ad315e1317431b06b590a). SHA-256 tệp GGUF là `9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031`. Từ thư mục chứa runtime và GGUF, chạy server ở loopback.

```powershell
.\llama-server.exe -m .\Qwen3-0.6B-Q8_0.gguf --host 127.0.0.1 --port 18149 --alias qwen3-t01 -c 4096 -np 1 -t 6 -ngl 0 --jinja --reasoning-format deepseek
```

Từ gốc repo, chạy chế độ model với seed 42, temperature 0, giới hạn 224 token và thinking tắt như cấu hình trong script.

```powershell
python -X utf8 aim/03-tool-mcp/T01/evaluate.py --port 18149 --baseline
python -X utf8 aim/03-tool-mcp/T01/evaluate.py --port 18149
```

## Phạm vi và quyết định triển khai

- Host dùng kết quả fixture làm nguồn trạng thái. Dữ liệu tổng hợp và model chạy trên loopback. Luồng này không cần credential hay API issue thật.
- Định dạng trace theo vòng `tool_use` → `tool_result` trên roadmap. Transport llama.cpp dùng `finish_reason=tool_calls` và message `role: tool`. Bài dùng `tool_choice=auto` để đo lựa chọn thật. Các chế độ `any`, chỉ định tool và `none` được mô tả trong tài liệu roadmap. Bài áp dụng schema nghiêm ở host và dùng schema mô tả của runtime khi đề xuất tool. [Roadmap AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3) · [llama.cpp server](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md) · [Định dạng lỗi và tool result](https://platform.claude.com/docs/en/agents-and-tools/tool-use/handle-tool-calls)
- Batch xử lý tuần tự và ghép mỗi kết quả theo ID. Host chặn gọi cùng mã lần hai, giới hạn sáu lời gọi mỗi ca. Bản demo model đọc lại kết quả trong một lượt tiếp theo ở ca S01. Ca thử sửa đối số được dựng có chủ đích ở offline. Fixture không có retry dịch vụ. MCP server, phân quyền connector và đánh giá cổng toàn module thuộc các checkpoint sau.
