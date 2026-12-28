# Module 2 — Skill

Đóng gói tri thức và quy trình lặp lại thành một skill có thể kích hoạt đúng, kiểm thử và chia sẻ an toàn. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m2)

## Checkpoint

| Bài | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật | Ôn lại bài đã làm |
|---|---|---|---|
| S01 — Agent Skill anatomy | [Bài tập](S01/exercise.md) | [Requirements](S01/requirements.md) | [Tóm tắt](S01/summary.md) |
| S03 — Skill testing & safety | [Bài tập](S03/exercise.md) | [Requirements](S03/requirements.md) | [Tóm tắt](S03/summary.md) |
| S04 — Description & trigger engineering | [Bài tập](S04/exercise.md) | [Requirements](S04/requirements.md) | [Tóm tắt](S04/summary.md) |
| S05 — Skill runtime, tools, scripts & permissions | [Bài tập](S05/exercise.md) | [Requirements](S05/requirements.md) | [Tóm tắt](S05/summary.md) |
| S06 — Skill instructions, workflows & feedback loops | [Bài tập](S06/exercise.md) | [Requirements](S06/requirements.md) | [Tóm tắt](S06/summary.md) |
| S07 — Skill distribution & lifecycle | [Bài tập](S07/exercise.md) | [Requirements](S07/requirements.md) | [Tóm tắt](S07/summary.md) |

## Cổng đánh giá và nguyên tắc chung

- Precision và recall của trigger đạt ngưỡng đội đặt trên ít nhất 20 prompt có nhãn. Kết quả đầu ra phải hơn baseline không dùng skill. Cần đồng đội review và xác nhận script cùng quyền.
- Mọi vòng kiểm tra rồi sửa cần giới hạn và trạng thái dừng rõ. Hỏi khi thiếu input bắt buộc. Khi script lỗi, trả lý do có thể xử lý. Tối đa hai lần thử lại với input đã sửa theo roadmap. Thao tác phá hủy không tự thử lại.
- Nạp ba tầng gồm metadata để khám phá, nội dung SKILL.md khi được chọn và tệp bổ sung khi cần. Tránh tham chiếu vòng. S02 có trong checklist về trace ba tầng nhưng không có đề riêng trên AIM hiện tại. Dùng trace hiện có để tham chiếu kiến thức này.

## Áp dụng vào dự án

Tái sử dụng bài Prompting thành [skill trích tiêu chí nghiệm thu](shared/acceptance-criteria-extraction/). Dùng skill cho quy trình chuyên môn, AGENTS.md cho quy ước repo, tool/MCP cho truy cập hệ thống và hook hoặc chính sách cho luật luôn phải được thực thi. Tùy client, lệnh gọi rõ ràng có thể bỏ qua bước tự chọn skill. Xem [báo cáo theo ca](shared/acceptance-criteria-extraction/evidence/run-4-results.md).

[Tình trạng và quy trình tiếp tục](../../workflow.md)
