# O02 — Retries & budgets

**Đề bài.** Phân lỗi và giữ kết quả đã xác minh khi vượt ngân sách.

**Cách làm.** Tối đa một retry ở tầng này cho tác vụ lặp an toàn. Backoff lũy thừa có jitter và xét Retry-After. Trần thời gian và số lời gọi dùng chung. Khi kinh phí không còn, trả phần tốt nhất. Khi có dịch vụ tính phí, cần ghi thêm hạn mức token và tiền.

**Kết quả.** Timeout phục hồi sau một retry. 403 và thao tác mô phỏng không idempotent dừng ngay. Ca 429 chạm trần trả kết quả unit đã có. Ca thời gian chặn chờ Retry-After quá dài.

[Code retry](../review.py) · [Log bốn kịch bản](../trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
