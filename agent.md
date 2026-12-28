# Hướng dẫn làm việc với dự án

## Mục tiêu sản phẩm

AI Personal Finance Assistant là ứng dụng Android tiếng Việt, dùng VND và ưu tiên xử lý trên thiết bị. Luồng chính ghi nhận giao dịch từ thông báo thuộc nguồn đã được bật, kiểm tra định dạng và trùng lặp, lưu vào danh sách chờ, rồi đề xuất danh mục để người dùng xác nhận. Nhập tay vẫn là một luồng chính của MVP. Căn cứ về ưu tiên, dữ liệu và tiêu chí nghiệm thu nằm trong [đặc tả gốc](docs/AI_Finance_Assistant_Project_Spec.md).

Bắt đầu PoC Android với thông báo giả lập. Kiểm tra trên ứng dụng ngân hàng thật chỉ dùng nguồn được chủ dự án đồng ý và ghi rõ điều kiện thử nghiệm. Dữ liệu bài AIM và test trong Git dùng mẫu tổng hợp hoặc đã ẩn danh. Giữ số tiền theo số nguyên VND, kiểm quyền ở phía ứng dụng và loại OTP, thông tin đăng nhập hoặc thông báo ngoài danh sách nguồn đã bật.

## Mở đúng nơi làm việc

- [Bài AIM](aim/) chia theo module và checkpoint. Đọc [sổ tay chuẩn bị](aim/00-prepare/prepare.md), đề bài và phản hồi mentor hiện có trước khi sửa. Đặt tài nguyên dùng chung trong `shared` của module.
- Khi làm Tool Calling, MCP, bắt đầu tại [requirements của module 3](aim/03-tool-mcp/requirements.md), rồi đọc hai tài liệu của checkpoint được giao.
- [FE](source/FE/README.md) dành cho giao diện, điều hướng và trạng thái hiển thị. [BE](source/BE/README.md) dành cho nghiệp vụ, parser, lưu trữ và gợi ý trên thiết bị. Đặc tả khuyến nghị bắt đầu với một ứng dụng Gradle.
- [Workflow](.github/workflows/aim-live-eval.yml) dùng cho bài đánh giá LLM. [Báo cáo run trước](aim/02-skill/shared/acceptance-criteria-extraction/evidence/live-review.md) ghi các số liệu lịch sử và điều kiện đo.

## Làm việc và bàn giao

Xem [workflow AIM và tiến độ](workflow.md) trước khi bắt đầu hoặc tiếp tục một checkpoint.

1. Làm bài AIM và mã sản phẩm trên máy. Kiểm tra `git status`, tài liệu và lệnh kiểm thử liên quan trước khi sửa.
2. Sau mỗi checkpoint, cập nhật `summary.md` bằng tiếng Việt ngay trong thư mục bài. Ghi yêu cầu, phản hồi mentor nếu có, cách làm, tệp và lệnh kiểm thử, kết quả thực đo và việc còn thiếu.
3. Ghi rõ loại kiểm thử đã thực hiện, chẳng hạn fixture offline, chạy LLM hay kiểm thử Android. Dẫn kết quả lịch sử về lần chạy tương ứng.
4. Báo đường dẫn và các điểm cần review trên VS Code. Chỉ commit, push, thay đổi pull request hoặc nộp bài AIM sau khi chủ dự án review và yêu cầu thao tác tương ứng.
