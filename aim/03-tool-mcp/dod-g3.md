# DoD G3 — Tool Calling, MCP

## Đối chiếu bảy tiêu chí

| Mục | Minh chứng |
|---|---|
| 1 · Tool schema | `get_issue_status` mô tả đúng mục đích, kiểm kiểu và định dạng trong host. Lỗi `is_error` có hướng sửa. [T01](T01/evidence.md) |
| 2 · MCP architecture | Client thật khởi tạo server qua stdio, khám phá tools, resources, prompts và tìm issue. Báo cáo giải thích khi nào dùng Streamable HTTP. [T02](T02/evidence.md) |
| 3 · Threat model và từ chối | Host và server áp quyền đọc. Log đo riêng hai ranh giới từ chối xóa, kiểm fixture giữ nguyên và marker credential vắng mặt. [T03](T03/evidence.md) |
| 4 · Bộ có nhãn | Qwen3 local chọn đúng 12/12 ca ở lượt hồi quy và 10/12 ở lượt gốc. Đo mã issue chính xác riêng trên các ca cần gọi tool. [T01](T01/evidence.md#kết-quả-kiểm-thử) |
| 5 · Trả kết quả cùng lượt | Lượt phát lại có hai `tool_use` trong cùng phản hồi. Host gửi cả hai `tool_result` trong message `user` kế tiếp, cùng ID và lỗi có hướng xử lý. [Kết quả nhiều lời gọi](#kết-quả-nhiều-lời-gọi) |
| 6 · Thiết kế tool | Chỉ công bố tool cần cho ý định tìm issue. Kết quả giữ mã dễ đọc, có giới hạn và đánh dấu khi bị cắt. [Thiết kế tool đọc](#thiết-kế-tool-đọc) |
| 7 · Strict tool use | Kiểm payload Messages cho Opus 5.5 và Sonnet 5.5 với `auto` khi cần tool, `none` cho lượt tổng hợp và `strict: true`. [Cấu hình Claude](#cấu-hình-claude) |

## Kết quả nhiều lời gọi

Hai lời gọi do fixture mô phỏng tạo ra trong cùng phản hồi của assistant. Host T01 tra `AIM-101` thành công và nhận lỗi cho `AIM-999`. Host thực thi đọc tuần tự, giữ thứ tự và ID, rồi gom kết quả vào một message `user` duy nhất liền sau message `assistant`. Kết quả lỗi có `is_error: true` và nhắc kiểm lại ID chính xác. [Bộ điều phối](T01/claude_turn.py) · [Trace hai model ID](T01/claude-turn-trace.json) · [Hợp đồng Claude cho nhiều lời gọi](https://platform.claude.com/docs/en/agents-and-tools/tool-use/parallel-tool-use)

## Thiết kế tool đọc

`search_issues` phục vụ tìm kiếm. T02 chỉ công bố tool này trong connector. `limit` mặc định và tối đa 20, giữ mã như `AIM-101` trong từng kết quả, sắp xếp theo mã và trả `truncated: true` nếu có thêm kết quả. Client MCP thật đã gọi với `limit=1` và xác minh dữ liệu bị cắt đúng. Test server từ chối bốn giới hạn sai. [Schema](shared/contract.py) · [Server](shared/server.py) · [Trace giới hạn đầu ra](dod-g3-search-trace.json)

Connector thực thi duy nhất thao tác đọc. Phần idempotency key áp dụng khi có tool ghi. Chính sách hiện tại từ chối ghi ngay cả khi host nhận xác nhận. Nếu phạm vi sau này có nghiệp vụ ghi, hợp đồng mỗi write cần yêu cầu idempotency key, lưu kết quả theo caller và key, trả lại kết quả khi lặp cùng payload và từ chối khi cùng key nhưng payload khác. [Cấu hình quyền](shared/policy.json) · [Log từ chối](T03/trace.json)

## Cấu hình Claude

Test hợp đồng xác nhận payload cho `claude-opus-5-5` và `claude-sonnet-5-5`. Tool dùng strict schema yêu cầu `issue_id` kiểu chuỗi và cấm trường thừa. Host tiếp tục kiểm chính xác định dạng mã trước khi tra dữ liệu. `auto` cho lượt có thể chọn tool, `none` cho lượt đọc kết quả và tổng hợp. Fixture thu payload và giả lập phản hồi ngay trên máy. Kết quả này xác minh cấu hình và cấu trúc message, chưa đo hành vi trên Claude API. [Mã cấu hình](T01/claude_turn.py) · [Trace payload](T01/claude-turn-trace.json) · [Tài liệu Claude về forced tool use](https://platform.claude.com/docs/en/agents-and-tools/tool-use/define-tools)

## Chạy lại

Cài phụ thuộc theo [hướng dẫn T02](T02/evidence.md#chạy-lại), rồi chạy từ thư mục gốc với Python của môi trường đó.

```powershell
python -X utf8 -m unittest discover -s aim/03-tool-mcp/T01 -v
python -X utf8 aim/03-tool-mcp/T01/verify_claude_turn.py
python -X utf8 aim/03-tool-mcp/shared/verify.py T02
python -X utf8 aim/03-tool-mcp/shared/verify.py T03
```
