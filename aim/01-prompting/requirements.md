# Module 1 — Prompting

Viết prompt có hợp đồng đầu ra rõ, cải thiện được bằng đo lường và xử lý dữ liệu không đáng tin ở đúng ranh giới. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m1)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật | Ôn lại bài đã làm |
|---|---|---|---|
| P01 — Instruction & context design | [Bài tập](P01-instruction-context/exercise.md) | [Requirements](P01-instruction-context/requirements.md) | [Tóm tắt](P01-instruction-context/summary.md) |
| P02 — Few-shot examples | [Bài tập](P02-few-shot/exercise.md) | [Requirements](P02-few-shot/requirements.md) | [Tóm tắt](P02-few-shot/summary.md) |
| P03 — Prompt robustness | [Bài tập](P03-prompt-robustness/exercise.md) | [Requirements](P03-prompt-robustness/requirements.md) | [Tóm tắt](P03-prompt-robustness/summary.md) |

## Cổng đánh giá và nguyên tắc chung

- Đo tỷ lệ đúng schema trên bộ đánh giá. AIM nêu mốc ít nhất 90% theo ngưỡng đội đặt, đồng thời cần cải thiện đo được so với prompt trước trên tập holdout.
- Khai báo rõ trường hợp thiếu thông tin, chẳng hạn UNKNOWN. Với câu dựa trên tài liệu, yêu cầu bằng chứng hoặc trích dẫn. Đưa câu không có đáp án vào bộ đánh giá.
- Xác thực bằng code trước khi chuyển output sang bước sau. Khi output sai, phản hồi lỗi validation cụ thể, cho sửa tối đa một hoặc hai lần theo cấu hình rồi trả lỗi rõ. Giữ phiên bản prompt, model và cách chấm để đối chiếu.

## Áp dụng vào dự án

Dùng tính năng Android trong đặc tả để trích tiêu chí nghiệm thu sang JSON cho QA. P01 chốt hợp đồng. P02 đo tác động của ví dụ. P03 đối chiếu lớp phòng vệ và tỷ lệ giữ đầu ra hữu ích. Tài nguyên dùng chung có trong [shared](shared/) và diễn giải triển khai ở [README](README.md).

[Tình trạng và quy trình tiếp tục](../../workflow.md)
