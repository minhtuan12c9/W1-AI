# T01 — Tóm tắt ôn tập

- **Đề bài.** Model đề xuất tool tra trạng thái issue và tham số. Host kiểm schema trước khi chạy rồi trả kết quả hoặc lỗi có cách sửa.
- **Cách làm.** Định nghĩa `get_issue_status` với một trường bắt buộc `issue_id` dạng `AIM-101`. Host chỉ đọc fixture sau khi qua validation. Kết quả mang ID gốc để model ghép đúng lời gọi. [Code](tool.py)
- **Kết quả.** 12/12 test host pass. Model local ở lượt hồi quy chọn đúng 12/12 ca và truyền đúng mã ở 6/6 ca cần tool. Input kiểu số trả `is_error=true` và không đọc fixture. [Báo cáo, log và lệnh chạy](evidence.md)
- **Điểm cần nhớ.** Schema kiểm mã có đúng dạng, còn tra fixture mới xác định mã có tồn tại. Kết quả model mới đo trên 12 ca hồi quy. Toàn bộ dữ liệu issue là giả lập.
