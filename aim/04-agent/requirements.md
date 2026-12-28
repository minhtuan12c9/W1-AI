# Module 4 — Agent

Xây agent tự chọn bước tiếp theo trong ranh giới về quyền, bằng chứng và tài nguyên. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m4)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| A01 — Agent loop | [Bài tập](A01/exercise.md) | [Requirements](A01/requirements.md) |
| A02 — Planning & state | [Bài tập](A02/exercise.md) | [Requirements](A02/requirements.md) |
| A03 — Agent evaluation | [Bài tập](A03/exercise.md) | [Requirements](A03/requirements.md) |
| A04 — Agent runtime & tool belt | [Bài tập](A04/exercise.md) | [Requirements](A04/requirements.md) |
| A05 — Context engineering & memory | [Bài tập](A05/exercise.md) | [Requirements](A05/requirements.md) |
| A06 — Guardrails, hooks, permissions & human-in-the-loop | [Bài tập](A06/exercise.md) | [Requirements](A06/requirements.md) |
| A07 — Subagents | [Bài tập](A07/exercise.md) | [Requirements](A07/requirements.md) |
| A08 — Observability & failure modes | [Bài tập](A08/exercise.md) | [Requirements](A08/requirements.md) |

## Cổng đánh giá và nguyên tắc chung

- Đạt pass^k ở mức đã thống nhất trên nhiệm vụ năng lực, bộ hồi quy đạt, chi phí và độ trễ trong ngân sách, không thực hiện hành động không thể hoàn tác khi chưa được duyệt.
- Giới hạn cứng số lượt, token, chi phí và thời gian. Phát hiện gọi lặp, trạng thái không đổi hoặc dao động qua lại. Khi dừng vì giới hạn, trả phần đã làm và trạng thái rõ.
- Kiểm tra hoàn thành bằng test hoặc bằng chứng từ tool. Tách retry API, tool và nhiệm vụ. Roadmap gợi ý API lỗi tạm thời tối đa 3, tool tối đa 2 khi lặp an toàn, nhiệm vụ tối đa 1 với kế hoạch mới. Tránh cộng dồn retry. Các con số thiết lập vòng lặp trong roadmap là mặc định học tập, cần chốt theo đánh giá.

## Áp dụng vào dự án

Dùng các tác vụ kỹ thuật trong dự án Android, chẳng hạn đọc log CI giả lập hoặc khôi phục kế hoạch refactor. Bắt đầu bằng một agent với tool chỉ đọc và fixture, thêm quyền khi bài yêu cầu.

[Tình trạng và quy trình tiếp tục](../../workflow.md)
