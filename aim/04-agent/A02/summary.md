# A02 — Planning & state

**Đề bài.** Giữ mục tiêu và tiến độ qua hai bước refactor tài liệu giả lập.

**Cách làm.** Ghi mục tiêu, kế hoạch, quyết định, bước đã xác minh và bước kế tiếp. Ghi file qua thay thế nguyên tử. Mỗi bước đổi tên có thể chạy lại an toàn nếu kết thúc giữa lúc ghi tài liệu và lưu trạng thái.

**Kết quả.** Hai tiến trình Python độc lập đã chạy. Tiến trình đầu chỉ đổi `api.txt`, tiến trình sau đọc checkpoint, kiểm file đã xác minh và chỉ đổi `usage.txt`.

[Kế hoạch và trạng thái khi dừng](plan-state.json) · [Log hai tiến trình](../shared/offline-trace.json) · [Code checkpoint](../shared/checkpoint.py)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
