# A06 — Guardrails, hooks, permissions & human-in-the-loop

Đưa kiểm soát bắt buộc vào host bằng code và quyền. [Roadmap gốc module 4](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m4)

## Kiến thức cần nắm

- Dùng allow/ask/deny, sandbox và hook trước/sau tool hoặc tại thời điểm hoàn thành, theo khả năng host. Kiểm tra hành vi khi có nhiều luật và áp dụng quy tắc hạn chế hơn.
- Đặt điểm duyệt người dùng trước tác động không thể hoàn tác hoặc tác động bên ngoài. Xác nhận gate hoàn thành dùng bằng chứng, kiểm phạm vi áp dụng cho các agent được giao việc nếu có.

## Tiêu chí checkpoint

Luật bắt buộc nằm trong hook/quyền. Hành động không thể hoàn tác cần người duyệt. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=21#item-21)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
