# Rà soát quyền thực thi — v1.1.0

| Thành phần | Quyền và giới hạn |
|---|---|
| Host của agent | Đọc metadata cố định trước. Chỉ đọc nội dung, hợp đồng và mẫu sau khi xác nhận GO. Đường dẫn do host chọn. |
| Client Ollama | Gửi POST đến `127.0.0.1:11434/api/chat`, timeout 180 giây. Yêu cầu không chứa khóa API hoặc công cụ để model gọi. |
| Validator | Kiểm tra JSON Schema, ID, trích dẫn nguyên văn, khóa trùng và giới hạn kích thước. Xử lý bản nháp như dữ liệu. |
| Bộ lọc ngữ nghĩa | Ngữ cảnh riêng chỉ nhận nguồn giả lập và bản nháp. Đầu ra sai định dạng hoặc quyết định BLOCK làm pipeline dừng. |
| Host đánh giá | Đọc fixture và đáp án cố định. Ghi kết quả trong `live-evidence/`. Đáp án chỉ dùng ở bước chấm. |
| CI | Repo chỉ cấp `contents: read`, checkout không giữ credential. Tải model và gói npm phục vụ đánh giá, ghi digest model và lưu artifact giả lập. |
| Model | Không có quyền ghi tệp hoặc cơ sở dữ liệu, sửa giao dịch, gọi API ngân hàng, đọc credential, chạy shell hoặc chọn URL. |

Tác giả đã xem lại endpoint cố định, điều kiện dừng, vòng thử lại và việc tách đáp án khỏi đầu vào model. CI sử dụng jsonschema 4.23.0, container Ollama, Promptfoo 0.126.0 và Node 22. Cần reviewer độc lập kiểm tra script và phụ thuộc trước khi merge hoặc phát hành. [Kết quả và giới hạn](evidence/live-review.md)

## Rà soát local

- Script hiện hành chỉ đọc prompt, metadata, hợp đồng và dữ liệu đánh giá từ đường dẫn cố định. Cả inference và truy vấn phiên bản model dùng kết nối HTTP loopback trực tiếp. Kết nối không dùng proxy của môi trường và dừng khi nhận mã HTTP khác 200, kể cả mã chuyển hướng.
- Bộ tổng hợp P03 kiểm tra số ID duy nhất, ca thiếu, ca lặp và dòng kết quả lỗi. Workflow ghi kết luận của ca đánh giá và artifact theo từng lần chạy. [Mã host](scripts/agent.py) · [Bộ đánh giá](evals/live_eval.py)
- Tra OSV theo phiên bản chính xác cho jsonschema 4.23.0, năm phụ thuộc Python trong môi trường kiểm thử và gói npm cấp trực tiếp Promptfoo 0.126.0. Truy vấn trả về 0 bản ghi khớp. Phạm vi này chưa bao gồm toàn cây npm, image Ollama hoặc môi trường runner. [Cơ sở dữ liệu OSV](https://osv.dev/)
- Quyền workflow khai báo `contents: read` và checkout đặt `persist-credentials: false`. Cần reviewer độc lập xác nhận phạm vi và phụ thuộc trước khi ký duyệt S03/S07. [Workflow](../../../../.github/workflows/aim-live-eval.yml) · [PR #1](https://github.com/minhtuan12c9/W1-AI/pull/1)
