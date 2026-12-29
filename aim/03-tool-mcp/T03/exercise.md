# T03 — Đề bài và phân tích

**AIM yêu cầu.** Host và server quyết định quyền. Bài mẫu là connector chỉ đọc từ chối lệnh xóa. Nộp link cấu hình quyền kèm log lần gọi bị từ chối. Mentor kiểm quyền tối thiểu, luật `allow / ask / deny`, test từ chối đạt và token không xuất hiện trong trace. [Checkpoint T03](https://aim-training-tan.vercel.app/roadmap?item=15#item-15)

**Phương án local.** Với fixture issue, cho phép đọc trong phạm vi đã cấp. Dùng `ask` cho tình huống cần xác nhận theo chính sách, chẳng hạn mở rộng phạm vi đọc. Từ chối xóa với caller chỉ đọc. Dùng marker bí mật giả lập để kiểm tra trace.

**Minh chứng cần chuẩn bị.** Ma trận quyền, một ca đọc được phép, một ca chờ duyệt và một ca xóa bị từ chối. Với ca từ chối, xác minh fixture không đổi, không tự retry và lỗi có lý do. Rà trace của các ca để xác nhận marker giả lập không xuất hiện.

**Bài làm.** Đã kiểm thử chính sách và ghi log từ chối ở host và server. [Minh chứng](evidence.md) · [Yêu cầu kỹ thuật](requirements.md)
