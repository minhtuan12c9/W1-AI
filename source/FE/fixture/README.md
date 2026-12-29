# Nguồn giao dịch mẫu

Ứng dụng Android debug độc lập, có nút **Gửi thanh toán 25.000 đ**. Mỗi lần gửi tạo một thông báo Android có tham chiếu riêng. Sổ Chi Tiêu tiếp nhận qua `NotificationListenerService` sau khi người dùng cấp quyền. App kiểm tra tên gói, chữ ký, kênh, nội dung mẫu và tham chiếu trước khi lưu giao dịch chờ.

Build, cài và thử cùng APK Sổ Chi Tiêu theo [hướng dẫn FE](../README.md). Khoản giả lập dùng ngày `24/06/2026` của kỳ mẫu để dễ đối chiếu số dư. Module này chỉ có bản debug.
