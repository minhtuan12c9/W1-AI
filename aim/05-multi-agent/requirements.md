# Module 5 — Multi-agent

Chạy các phiên song song có trách nhiệm độc lập, rồi tích hợp có kiểm chứng. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m5)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| M01 — Agent multiplexing | [Bài tập](M01/exercise.md) | [Requirements](M01/requirements.md) |
| M02 — Delegation contracts | [Bài tập](M02/exercise.md) | [Requirements](M02/requirements.md) |
| M03 — Result reconciliation | [Bài tập](M03/exercise.md) | [Requirements](M03/requirements.md) |

## Cổng đánh giá và nguyên tắc chung

- Kết quả gộp qua test chung. Cải thiện chất lượng so với một agent phải tương xứng với phần token và công review tăng thêm.
- Đặt trần số worker, độ sâu giao việc, lượt và thời gian từng worker. Không giao việc vòng về parent. Chỉ thử lại worker thất bại tối đa một lần với brief đã sửa, rồi chuyển giao hoặc báo người phụ trách.
- Worker trả kèm bằng chứng. Integrator giữ lại mâu thuẫn chưa giải quyết, kiểm tra tác dụng phụ và dùng nhánh/worktree riêng cho từng thay đổi.

## Áp dụng vào dự án

Chọn các việc độc lập như test, tài liệu và xem hợp đồng API của cùng lát chức năng. Chạy thử khi được chủ dự án yêu cầu và có cơ chế cô lập tương ứng.

[Tình trạng và quy trình tiếp tục](../../workflow.md)
