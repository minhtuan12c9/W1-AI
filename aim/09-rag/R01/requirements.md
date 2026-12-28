# R01 — Retrieval pipeline

Chuẩn bị tài liệu, tìm trích đoạn và trả lời có nguồn. [Roadmap gốc module 9](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m9)

## Kiến thức cần nắm

- Luồng gồm corpus, chunk có provenance, index, retriever, chọn top-k, chèn vào prompt và trích dẫn trong câu trả lời. Chọn kích thước/overlap theo cấu trúc và giữ metadata kiểm quyền.
- Hiểu semantic embeddings, BM25, hybrid search, làm giàu ngữ cảnh chunk và reranking. Classic RAG truy xuất trước khi sinh câu trả lời. Agentic RAG gọi search theo nhu cầu có giới hạn. Luật bắt buộc nằm ở chỉ dẫn hoặc code.

## Tiêu chí checkpoint

Mỗi chunk giữ nguồn và chỉ đưa vài đoạn liên quan nhất vào context. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=35#item-35)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
