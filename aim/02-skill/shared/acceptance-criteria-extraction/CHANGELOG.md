# Nhật ký thay đổi

## 1.0.0 — 26/12/2026, đề xuất chờ review

- Người phụ trách là `minhtuan12c9`.
- Đóng gói skill trích tiêu chí nghiệm thu, gồm metadata, quy trình có giới hạn, script, hợp đồng và mẫu đầu ra.
- Sau đánh giá v0.1, bổ sung cách nhận diện “tìm” và phân biệt yêu cầu giải thích ở đầu câu với chỉ dẫn ở cuối câu. Kiểm thử lại trên cùng bộ ca phát triển.
- Bộ minh chứng có 28 ca kích hoạt có nhãn, 12 ca so sánh đầu ra, 10 ca kiểm thử an toàn và trace nạp skill, sửa kết quả.
- Số liệu giai đoạn này dùng nguyên mẫu offline. Đánh giá native LLM và review độc lập còn chờ ở thời điểm đó. [Đánh giá v0.1](evidence/evaluation-v0.1.txt) · [Đánh giá v1.0](evidence/evaluation.txt)

## 1.1.0 — 27/12/2026, bản sửa đề xuất sau phản hồi của mentor

- Chuyển định tuyến sang GO/NO-GO theo ngữ cảnh bằng LLM. Thêm phân loại ý định, xác nhận GO độc lập và kiểm tra bằng chứng nguyên văn.
- Chạy Qwen3:4B trên Ollama, giới hạn định dạng JSON và thêm bộ lọc ngữ nghĩa. Tái sử dụng validator kiểm tra schema và căn cứ nguồn.
- Giữ nguyên bộ 10 ca P02 cho so sánh zero-shot/four-shot và baseline so với skill. S04 có 26 ca định tuyến và 10 ca hồi quy. P03 dùng 12 ca phòng vệ xác định trước.
- GitHub Actions lưu output gốc, điểm số, thông tin lần chạy, quyết định của bộ lọc và các lỗi một phần.
- Run 3 ghi P02 đạt 3/10 → 10/10 và S03 đạt 3/10 → 8/10. Run 4 ghi S04 đạt 36/36, P03 xử lý an toàn 12/12 và giữ được trích xuất hợp lệ ở 8/12 ca. [Báo cáo](evidence/live-review.md)
- Bản phát hành còn ở trạng thái đề xuất. Cần review độc lập và xác nhận ngưỡng của đội trước khi merge.
