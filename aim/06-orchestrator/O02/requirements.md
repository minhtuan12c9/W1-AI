# O02 — Retries & budgets

Dừng hoặc khôi phục khi tool lỗi hay hao ngân sách. [Roadmap gốc module 6](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m6)

## Kiến thức cần nắm

- Tách 429, 529, 5xx, timeout khỏi lỗi tham số, quyền và không tìm thấy. Dùng backoff lũy thừa, jitter, Retry-After và khóa idempotency khi cần.
- Đo token, tiền, thời gian, bước và fan-out. Hiểu các trạng thái circuit breaker đóng, mở và thử lại có kiểm soát. Đặt timeout và đường fallback.

## Tiêu chí checkpoint

Tách lỗi tạm thời/vĩnh viễn, giới hạn retry có backoff, không lặp tác dụng phụ, trả best-so-far khi hết ngân sách. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=28#item-28)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
