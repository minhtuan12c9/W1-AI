# W01 — Prompt chaining & routing

Dựng workflow theo các bước có cổng kiểm tra ở giữa. [Roadmap gốc module 7](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m7)

## Kiến thức cần nắm

- Mỗi bước có hợp đồng input/output và gate do code thực thi. Router có ngưỡng tin cậy và tuyến dự phòng hoặc báo người kiểm.
- Thử input hoặc output sai schema để chứng minh bước sau không chạy. Khi dùng phần tiền tố lặp, hiểu prompt caching theo nền tảng.

## Tiêu chí checkpoint

Output giữa sai thì dừng, router có fallback lúc không chắc. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=30#item-30)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
