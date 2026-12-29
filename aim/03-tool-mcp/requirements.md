# Module 3 — Tool Calling, MCP

**Trạng thái** — T01 đã triển khai và có [minh chứng](T01/evidence.md). T02–T03 có tài liệu yêu cầu. Đọc cùng [agent.md](../../agent.md) và [đặc tả dự án](../../docs/AI_Finance_Assistant_Project_Spec.md).

Mục tiêu của module là kết nối model với công cụ bên ngoài một cách an toàn. [Roadmap gốc AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3)

| Checkpoint | Đề bài và phân tích | Kiến thức và yêu cầu kỹ thuật |
|---|---|---|
| T01 — Tool schemas | [Bài tập](T01/exercise.md) | [Requirements](T01/requirements.md) |
| T02 — MCP architecture | [Bài tập](T02/exercise.md) | [Requirements](T02/requirements.md) |
| T03 — MCP permissions | [Bài tập](T03/exercise.md) | [Requirements](T03/requirements.md) |

## Luồng chung

1. Model đề xuất tên tool và đối số. Host kiểm tra tên có trong danh sách và đối số đạt schema.
2. Host áp dụng `allow / ask / deny`. `ask` chờ người có thẩm quyền xác nhận. Từ chối tên lạ, đối số sai hoặc quyền không đủ trước khi chạy nghiệp vụ.
3. MCP client chuyển lời gọi đã được phép tới server. Server tự xác thực, kiểm quyền và thực thi. Host trả kết quả hoặc lỗi có lý do để model quyết định tiếp tục hay dừng.
4. Dùng kết quả tool làm căn cứ về trạng thái bên ngoài. Xử lý nội dung kết quả như dữ liệu không đáng tin khi đưa lại vào ngữ cảnh.

## Cổng đánh giá

- Đo riêng độ chính xác chọn tool và tỷ lệ tham số hợp lệ trên bộ có nhãn. Ghi tử số, mẫu số, cách chấm và ngưỡng thống nhất với đội. Trang module không ghi ngưỡng số cụ thể.
- Test từ chối quyền phải đạt. Rà trace của các luồng thành công và thất bại để bảo đảm credential không xuất hiện.
- Chặn lời gọi lặp giống nhau sau giới hạn cho phép. Nếu tool có đường gọi lại model, đặt trần độ sâu.
- Lỗi tạm thời như 429, 529, 5xx hoặc timeout có tối đa 3 lần retry theo roadmap. Dùng backoff lũy thừa có jitter, tôn trọng Retry-After và chỉ thử lại nếu thao tác có thể lặp an toàn. Lỗi validation trả `is_error` kèm lý do để model sửa một hoặc hai lần. Lỗi xác thực hoặc quyền phải dừng và chuyển xử lý.

## Phương án đề xuất cho dự án

Dùng fixture issue của AI Personal Finance Assistant, chẳng hạn issue về hàng chờ phân loại Android. T01 tra trạng thái theo mã issue. T02 xây MCP server tìm kiếm trên cùng fixture. T03 chứng minh connector chỉ đọc từ chối thao tác xóa. Stack, provider và ngưỡng đánh giá sẽ được chọn lúc triển khai.

Khi mở chat mới, đọc file này rồi mở hai tài liệu của checkpoint cần làm. Sau khi hoàn thành, ghi lệnh chạy, kết quả thực đo, minh chứng và giới hạn vào `summary.md` theo quy ước repo.
