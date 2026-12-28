# P03 — Prompt robustness

Giữ ranh giới giữa chỉ dẫn tin cậy và nội dung nguồn khi xử lý tài liệu. [Roadmap gốc module 1](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m1)

## Kiến thức cần nắm

- Chỉ dẫn trực tiếp đến từ yêu cầu, chỉ dẫn gián tiếp nằm trong dữ liệu như tài liệu hoặc kết quả tool. Phân biệt injection qua ranh giới dữ liệu với jailbreak hướng vào giới hạn của model.
- Tách dữ liệu khỏi chỉ dẫn, giới hạn công cụ và quyền, kết hợp allowlist và validator. Đặc biệt kiểm soát trường hợp đồng thời có dữ liệu riêng tư, nội dung không đáng tin và kênh gửi ra ngoài. Đo cả chặn sai và khả năng giữ đầu ra hữu ích.

## Tiêu chí checkpoint

Phân biệt prompt injection trực tiếp và gián tiếp. Minh chứng cho thấy pipeline kiểm tra output bằng validator. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=6#item-6)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md) · [Tóm tắt bài đã làm](summary.md)
