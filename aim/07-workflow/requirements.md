# Module 7 — Workflow

Dùng pipeline có các bước xác định để vận hành bài toán GenAI có thể kiểm thử và theo dõi. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m7)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| W01 — Prompt chaining & routing | [Bài tập](W01/exercise.md) | [Requirements](W01/requirements.md) |
| W02 — Parallel & evaluator workflows | [Bài tập](W02/exercise.md) | [Requirements](W02/requirements.md) |
| W03 — Shipped GenAI solution | [Bài tập](W03/exercise.md) | [Requirements](W03/requirements.md) |

## Cổng đánh giá và nguyên tắc chung

- Qua production readiness review với bộ đánh giá, SLO về độ trễ và chi phí mỗi tác vụ, monitoring, runbook, kill switch, phiên bản model ghim và rà soát an toàn.
- Validate input/output từng bước, yêu cầu nguồn ở bước cần grounding, có đường báo lỗi hoặc escalation. Graph không vòng hoặc có bộ đếm rõ, có timeout toàn run và hàng đợi lỗi cho việc vượt trần.
- Retry từng bước với lỗi tạm thời tối đa 3 lần, backoff có jitter. Replay toàn run cần quyết định thủ công và tính lặp an toàn. Checklist W04 đề cập vận hành trên stack được duyệt cùng quản lý secrets, tracing và báo chi phí. AIM hiện không có đề W04 riêng.

## Áp dụng vào dự án

Chọn quy trình xác định trước của dự án, chẳng hạn đọc yêu cầu, phân nhóm và tạo ca kiểm thử để QA duyệt. Bản demo dùng dữ liệu phù hợp với quyền đã cấp.

[Tình trạng và quy trình tiếp tục](../../workflow.md)
