# A01 — Agent loop

**Đề bài.** Xây vòng đọc log CI, kiểm tác vụ, đánh giá dữ kiện và dừng.

**Cách làm.** Host kiểm số lượt, token và thời gian trước khi gọi model. Mỗi tool có chính sách phía host. Finish chỉ qua khi đã đọc đủ hai nguồn. Ca không đủ dữ kiện trả `insufficient_evidence`.

**Kết quả.** Lượt đầu Qwen3 gọi lặp và dừng `repeated_action`. Sau khi giới hạn hành động theo nguồn chưa đọc, lượt `CI-UNIT` hoàn thành sau ba lượt, dùng 133 token. Bộ hồi quy xác nhận trần lượt, token, thời gian và các stop reason, gồm `max_tokens`, `pause_turn`, `refusal` và `stop_sequence`.

[Runtime](../shared/agent.py) · [Cấu hình](../shared/runtime.json) · [Trace model sau khi sửa](../shared/live-trace.json) · [Trace lặp](../shared/live-baseline-trace.json) · [Trace hồi quy](../shared/offline-trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
