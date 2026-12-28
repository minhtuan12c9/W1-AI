# Module 9 — RAG

Truy xuất kiến thức có nguồn gốc, kiểm quyền và trả lời bám nguồn. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m9)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| R01 — Retrieval pipeline | [Bài tập](R01/exercise.md) | [Requirements](R01/requirements.md) |
| R02 — Groundedness evaluation | [Bài tập](R02/exercise.md) | [Requirements](R02/requirements.md) |

## Cổng đánh giá và nguyên tắc chung

- Checklist yêu cầu giải thích chuỗi retrieve → augment → generate, khi nào dùng classic hoặc agentic RAG, và vai trò của truy xuất/trích dẫn trong R01 và R02.
- Đánh giá truy xuất và câu trả lời riêng, gồm ca không có đáp án và khả năng nói không tìm thấy. Chỉ truy xuất corpus được phép, giữ nguồn và phạm vi quyền. Dùng luồng và cổng kiểm soát chung của roadmap khi vận hành.

## Áp dụng vào dự án

Dùng bản sao đặc tả Android và tài liệu được phép. Không dùng thông báo ngân hàng thật hoặc dữ liệu tài chính riêng tư trong fixture.

[Tình trạng và quy trình tiếp tục](../../workflow.md)
