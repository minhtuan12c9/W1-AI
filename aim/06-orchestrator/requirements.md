# Module 6 — Orchestrator

Điều phối nhiều bước hoặc worker có ngân sách và khả năng xử lý lỗi từng phần. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m6)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| O01 — Routing & worker orchestration | [Bài tập](O01/exercise.md) | [Requirements](O01/requirements.md) |
| O02 — Retries & budgets | [Bài tập](O02/exercise.md) | [Requirements](O02/requirements.md) |
| O03 — Evaluator & aggregation | [Bài tập](O03/exercise.md) | [Requirements](O03/requirements.md) |

## Cổng đánh giá và nguyên tắc chung

- Hệ điều phối phải hơn phương án đơn giản trên bộ đánh giá trong ngân sách tương đương. Thử lỗi và kiểm fallback hoặc escalation chạy đúng.
- Dùng ngân sách chung, giới hạn fan-out và số vòng chấm sửa, dừng khi không cải thiện. Chặn orchestrator tự sinh lại. Dùng circuit breaker cho lỗi lặp nếu phù hợp.
- Chỉ tổng hợp nhận định truy được về worker và bằng chứng. Chỉ định lớp sở hữu retry, đặt ngân sách retry và yêu cầu tính lặp an toàn hoặc idempotency key. Hết ngân sách trả kết quả tốt nhất kèm trạng thái.

## Áp dụng vào dự án

Dùng ví dụ phân tích sự cố giả lập theo các thành phần Android, đo router cố định trước khi thử điều phối động.

[Tình trạng và quy trình tiếp tục](../../workflow.md)
