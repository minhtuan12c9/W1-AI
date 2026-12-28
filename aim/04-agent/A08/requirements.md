# A08 — Observability & failure modes

Ghi trace và phân loại lý do agent thất bại. [Roadmap gốc module 4](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m4)

## Kiến thức cần nắm

- Trace model call, tool call, quyết định, giới hạn, phiên bản prompt/model và số liệu theo span. Lọc dữ liệu nhạy cảm trước khi lưu.
- Phân loại lặp, sai tool/đối số, bịa dữ kiện, hoàn thành sớm, từ chối, hết ngân sách và dữ liệu không đáng tin. Dùng transcript để tạo ca hồi quy và cảnh báo khi lặp hoặc hết ngân sách.

## Tiêu chí checkpoint

Mỗi run có trace ID, tool, token, độ trễ, lý do dừng. Lỗi quan sát được trở thành ca đánh giá. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=23#item-23)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
