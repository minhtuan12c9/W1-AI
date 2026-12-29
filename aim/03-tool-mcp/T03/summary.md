# T03 — Tóm tắt ôn tập

- **Đề bài.** Dùng quyền tối thiểu và chứng minh connector chỉ đọc từ chối xóa issue.
- **Cách làm.** Host áp `allow / ask / deny`. Server chỉ cấp `issues:read` và tự kiểm phạm vi quyền trước khi đọc fixture. Test đưa xác nhận qua luồng host riêng.
- **Kết quả.** Host không gửi yêu cầu xóa. Test gọi trực tiếp server nhận `PERMISSION_DENIED`. Fixture giữ nguyên, không có retry, marker giả lập vắng mặt trong trace và stderr. [Cấu hình, log và lệnh chạy](evidence.md)
- **Điểm cần nhớ.** Tool chỉ là đề xuất. Quyền đến từ host và server. Demo dùng stdio, phần OAuth và audience áp dụng khi triển khai transport HTTP có xác thực.
