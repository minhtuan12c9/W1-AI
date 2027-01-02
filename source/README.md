# AI Personal Finance Assistant

## Mục tiêu sản phẩm

AI Personal Finance Assistant là dự án ứng dụng Android quản lý thu chi cá nhân cho người dùng tại Việt Nam. Ứng dụng dùng tiếng Việt, ghi nhận số tiền bằng VND và ưu tiên lưu trữ, xử lý trên thiết bị. Bản thử nghiệm dự kiến được phát hành dưới dạng APK.

Việc mở ứng dụng và nhập lại từng khoản thanh toán dễ khiến người dùng bỏ sót giao dịch. Ý tưởng của dự án là dùng thông báo ngân hàng đã được cho phép để điền sẵn thông tin giao dịch. Ứng dụng gợi ý danh mục, còn người dùng xác nhận hoặc sửa. Nhập tay vẫn là luồng chính cho tiền mặt, giao dịch thiếu thông báo và người dùng muốn ghi chép thủ công.

**Trạng thái hiện tại.** App có hướng dẫn cấp quyền lần đầu và theo dõi biến động TPBank đã được người dùng bật. Khoản chi, gồm thanh toán QR, vào danh sách chờ chọn danh mục. Khoản thu có thể cộng vào một trong hai nhóm ngân sách. [BE trên thiết bị](BE/README.md) lưu giao dịch, cấu hình và tính ngân sách. [Ứng dụng phát mẫu](FE/fixture/README.md) dành cho thử nghiệm debug.

- [Yêu cầu chức năng](requirements.md) ghi logic ngân sách từ bảng theo dõi cá nhân, luồng chọn nhanh danh mục và thông báo tổng kết hằng ngày.
- [Lộ trình triển khai](roadmap.md) ghi thứ tự build, trạng thái từng giai đoạn, điều kiện nghiệm thu và cách lưu bằng chứng.
- [Đặc tả gốc](../docs/AI_Finance_Assistant_Project_Spec.md) mô tả phạm vi MVP và thiết kế kỹ thuật.

## Luồng ghi nhận giao dịch

1. Người dùng chọn nguồn ngân hàng muốn theo dõi và cấp quyền đọc thông báo trong Android. Nếu từ chối, người dùng vẫn có thể dùng ứng dụng để nhập tay.
2. Khi nguồn đã bật gửi thông báo, ứng dụng kiểm tra mẫu, xác định số tiền và chiều tiền vào hoặc ra, rồi kiểm tra trùng lặp. Mẫu thiếu dữ kiện hoặc có số tiền mơ hồ cần được xem lại trước khi ghi nhận.
3. Giao dịch hợp lệ được lưu vào **Chờ phân loại**. Ví dụ, với khoản chi `25.000 đ`, ứng dụng có thể gợi ý **Ăn uống**, **Mua sắm** và nút **Khác** để mở danh sách đầy đủ.
4. Người dùng chọn danh mục ngay trên thông báo hoặc xử lý sau trong danh sách chờ. Giao dịch đã lưu vẫn có trong danh sách nếu người dùng bỏ qua lời nhắc hoặc tắt quyền hiển thị thông báo của ứng dụng.

## Chức năng của bản khả dụng tối thiểu (MVP)

| Nhóm chức năng | Phạm vi dự kiến |
| --- | --- |
| Thiết lập và quyền (F01) | Giải thích quyền, chọn nguồn ngân hàng, bật hoặc tắt theo dõi, hiển thị trạng thái quyền. |
| Ghi chép thủ công (F02) | Thêm, sửa, xóa giao dịch khi ngoại tuyến. Ghi số tiền, loại giao dịch, danh mục, thời gian và ghi chú. |
| Ghi nhận từ thông báo (F03–F06) | Tiếp nhận thông báo từ nguồn đã bật, trích xuất theo mẫu đã kiểm chứng, lọc nội dung không liên quan, chống trùng, lưu giao dịch chờ và cho phép chọn nhanh danh mục. |
| Danh mục, lịch sử và báo cáo (F07) | Xem và lọc giao dịch. Tổng hợp thu, chi và chênh lệch theo tháng. Xử lý chuyển nội bộ và hoàn tiền để tránh tính sai hoặc tính hai lần. |
| Ngân sách (F08) | Chia tiền đầu kỳ cho Nhu cầu bắt buộc và Chi tiêu cá nhân, tự tính phần dành tiết kiệm. Theo dõi dự kiến, thực chi, số còn lại theo ngày và cảnh báo ngưỡng. |
| Tổng kết hằng ngày (APP-06) | Nhận thông báo theo giờ tự chọn với số chi, số còn lại và chênh lệch so với dự kiến của hai nhóm. |
| Gợi ý danh mục trên thiết bị (F09) | Dùng từ khóa tiếng Việt và lịch sử người dùng đã xác nhận để đề xuất danh mục. Khi dữ liệu còn ít, ứng dụng vẫn cho chọn danh mục trực tiếp. |
| Kiểm soát dữ liệu (F10) | Xuất CSV đến vị trí người dùng chọn, xóa dữ liệu trong ứng dụng và đặt lại lịch sử dùng để cá nhân hóa gợi ý. |

Phần AI của MVP tập trung vào gợi ý danh mục. Phương án khởi đầu dùng quy tắc và thống kê đơn giản trên thiết bị. Số tiền và chiều tiền lấy từ mẫu thông báo hợp lệ hoặc từ thông tin người dùng nhập. Danh mục do người dùng xác nhận.

Ứng dụng giới hạn xử lý ở các nguồn đã bật, loại OTP và thông tin đăng nhập, đồng thời mặc định bỏ nội dung thông báo gốc sau khi xử lý. Thông tin tài chính được ẩn trên màn hình khóa theo mặc định. Các luồng cốt lõi được thiết kế để hoạt động ngoại tuyến.

## Ý tưởng mở rộng

- **Nhập bằng câu tiếng Việt (SHOULD).** Câu “Sáng ăn phở 40k, xăng 70k” tạo hai bản nháp để người dùng duyệt trước khi lưu.
- **Nhận dạng hóa đơn (LATER).** Đọc ảnh hóa đơn, đưa số tiền để người dùng xác nhận và kiểm tra trùng.
- **Hỏi đáp và phân tích chi tiêu (LATER).** Trả lời câu hỏi dựa trên giao dịch đã ghi nhận, giải thích biến động, dự báo chi tiêu và hỗ trợ mục tiêu tiết kiệm hoặc khoản định kỳ.
- **Đồng bộ và kết nối ngân hàng (LATER).** Xem xét đồng bộ nhiều thiết bị và API ngân hàng chính thức khi có cơ chế đồng ý riêng và quyền truy cập phù hợp.

## Cấu trúc và bước triển khai đầu tiên

| Thư mục | Phạm vi |
| --- | --- |
| [FE](FE/README.md) | Giao diện Android, điều hướng, trạng thái quyền và các màn hình thiết lập, tổng quan, giao dịch, chờ phân loại, ngân sách, cài đặt. |
| [BE](BE/README.md) | Nghiệp vụ chạy trong ứng dụng Android, gồm tiếp nhận thông báo, trích xuất, chống trùng, lưu trữ, gợi ý và tính tổng. |

Đặc tả đề xuất bắt đầu với một mô-đun Gradle cho ứng dụng Android, dùng Kotlin, Jetpack Compose và Room. Bước đầu là làm bản thử nghiệm kỹ thuật (PoC) với thông báo giả lập để kiểm tra quyền, tiếp nhận thông báo và xác nhận danh mục. Sau đó mới kiểm chứng trên ít nhất một ứng dụng ngân hàng thật được chủ dự án đồng ý và ghi rõ điều kiện thử nghiệm trước khi mở rộng phần tự động ghi nhận giao dịch.
