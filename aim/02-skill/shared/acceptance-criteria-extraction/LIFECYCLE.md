# S07 — Phân phối và vòng đời

Người phụ trách là `minhtuan12c9`. Phiên bản 1.1.0 ở trạng thái đề xuất. Khi phát hành cho một dự án, đặt thư mục có tên `acceptance-criteria-extraction` vào vị trí skill mà host hỗ trợ sau khi kiểm tra quyền và tương thích. Bản cài toàn cục cần chủ tài khoản duyệt.

## Quy trình phát hành

1. Tạo PR kèm bộ đánh giá và nhật ký thay đổi.
2. Mentor hoặc đồng đội review script, quyền, bộ ca kích hoạt có ngữ cảnh, ngưỡng precision/recall và chất lượng đầu ra.
3. Merge khi có phê duyệt độc lập. Gắn tag sau khi quyết định phát hành được thông qua.

PR #1 đang theo dõi bản đề xuất. Báo cáo lưu kết quả đo, giới hạn và các bước còn chờ review. [PR #1](https://github.com/minhtuan12c9/W1-AI/pull/1) · [Minh chứng](evidence/live-review.md)

## Bảo trì và ngừng dùng

Tăng MAJOR khi hợp đồng hoặc quy trình mất tương thích, MINOR khi thêm phạm vi mà vẫn tương thích, PATCH cho sửa lỗi hoặc tinh chỉnh mô tả. Khi thay đổi, chạy lại kiểm thử, bổ sung ca mới do reviewer giữ và so kết quả với phiên bản trước. Ghi model, phiên bản và cấu hình nếu chạy LLM. Dùng commit revert đã review khi cần quay lại.

Khi thay thế hoặc phát hiện skill thiếu an toàn, người phụ trách ghi ngày, phương án thay thế và thời gian chuyển đổi 30 ngày. Nếu có sự cố an toàn, tắt ngay. Gỡ skill khỏi danh sách khám phá sau review và giữ minh chứng trong Git. Review lại trước khi triển khai và sau các thay đổi hợp đồng hoặc an toàn.

Bản 1.0.0 ngoại tuyến được thay thế làm runtime hiện hành từ bản sửa ngày 27/12/2026. Script và log của bản này được giữ để đối chiếu minh chứng. Bản 1.1.0 còn ở giai đoạn đề xuất; mốc ngừng dùng của bản đó sẽ được xác định khi có quyết định phát hành hoặc thay thế.
