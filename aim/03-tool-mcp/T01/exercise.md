# T01 — Đề bài và phân tích

**AIM yêu cầu.** Bài mẫu tra trạng thái issue. Nộp link code định nghĩa tool và log một lần gọi đúng, một lần trả lỗi. Mentor kiểm mô tả tool, validation theo schema và lỗi `is_error` kèm lý do để model sửa. [Checkpoint T01](https://aim-training-tan.vercel.app/roadmap?item=13#item-13)

**Phương án local.** Dùng `get_issue_status` nhận mã issue và đọc fixture. Host kiểm tra trường bắt buộc, kiểu và định dạng trước khi tra cứu. Với ca thiếu hoặc sai kiểu mã, trả lý do cụ thể và xác minh hàm đọc fixture chưa chạy.

**Minh chứng cần chuẩn bị.** Schema, mô tả tool, log input và kết quả theo ID lời gọi, ca đúng, ca lỗi và cách chạy lại. Có thể đưa ca không cần tool vào bộ có nhãn để chấm chọn tool.

**Bài làm.** Tra một issue theo mã `AIM-…` trên fixture chỉ đọc. Xem schema, test và cách tái hiện trong [tóm tắt T01](summary.md). [Yêu cầu kỹ thuật](requirements.md)
