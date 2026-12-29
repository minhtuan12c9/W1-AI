# Kiểm chứng nguồn TPBank Mobile

## Mẫu và phạm vi

Thiết bị thử là Vivo API 37, cài TPBank Mobile `10.12.71` với gói `com.tpb.mb.gprsandroid`. Ảnh do chủ dự án cung cấp cho thấy tin **Giao dịch thành công** và một tin biến động tách riêng. Tin biến động có các trường `PS`, `SD`, `SD khả dụng`, `ND` và `Số GD`. Chỉ tin biến động có `PS` âm cùng nội dung chuyển tiền mới được xem là khoản chuyển đi. Tin báo thành công chung không đủ dữ liệu để tạo khoản chi.

Ví dụ tổng hợp từ cấu trúc đã quan sát. Tất cả giá trị dưới đây là giả lập.

```text
(TPBank):
PS: -25.000 VND
SD: 3.000.000 VND
SD khả dụng: 3.000.000 VND
ND: chuyen tien
Số GD: 123X000000000001
```

## Xử lý trong bản debug

- Chỉ xét thông báo do đúng gói TPBank phát sau khi người dùng bật nguồn. Bỏ qua OTP, giao dịch lỗi, tiền vào, mẫu thiếu dữ kiện và thông báo tổng hợp. `PS` là số tiền giao dịch, các trường `SD` là số dư.
- Lưu số tiền VND, ngày nhận trên điện thoại, nguồn TPBank và dấu vân tay SHA-256 của số giao dịch. Nội dung thông báo, ghi chú chuyển tiền, thông tin tài khoản và số giao dịch gốc không được lưu trong app. Thông báo TPBank gốc vẫn thuộc quyền quản lý của Android và TPBank.
- Dùng danh sách chờ và banner chọn nhanh của G0. Khoản TPBank dùng ngày phát thông báo, nên ngân sách mẫu chỉ thay đổi nếu ngày đó thuộc kỳ đang xem.

## Thử trên Vivo

1. Mở **Sổ Chi Tiêu → Cài đặt → Thiết lập theo dõi**, bật **TPBank Mobile** và giữ quyền đọc thông báo, quyền nhắc phân loại.
2. Khi có khoản chuyển đi thực tế, để nguyên thông báo TPBank và kiểm tra banner Sổ Chi Tiêu hiển thị đúng số tiền. Nếu chưa thấy banner, kiểm tra bảng thông báo và danh sách chờ.
3. Chọn danh mục, kiểm tra đúng một dòng **Chuyển khoản TPBank** trong **Giao dịch**. So số tiền với `PS` và ngày nhận. Khi trình lắng nghe kết nối lại, thông báo lặp cùng số giao dịch phải giữ nguyên kết quả.

## Kết quả kiểm chứng với push thật

- Trên Vivo, lần đầu bộ nhận diện bỏ qua push thật vì quy tắc từ ảnh dự kiến `Số GD` có dấu `/`. Push thực tế dùng mã có chữ và số. [Parser trong BE](src/main/kotlin/vn/so/chitieu/bank/TpBankTransfer.kt) đã cập nhật theo mẫu thật. Các giá trị nhận dạng thật được giữ ngoài tài liệu và repo.
- Build và lint debug thành công. Đã chạy tám ca tổng hợp và đối chiếu trực tiếp bộ nhận diện với push còn trên Vivo. Bản đã sửa đọc lại push đó, lưu một khoản có số tiền khớp `PS` và đăng thông báo chọn nhanh. Sau khi kết nối lại listener với cùng push, app vẫn chỉ có một khoản.
- Khoản thực tế được giữ ở **Chờ phân loại** để chủ dự án tự chọn danh mục. Push được đọc lại sau khi cập nhật, nên cần một push mới để đánh giá thời gian banner từ lúc chuyển khoản ở bản này.

## Độ ổn định khi Vivo dọn đa nhiệm

Trong lần thử sau bản cập nhật giao diện, nhật ký Vivo cho thấy trình dọn đóng tiến trình lúc `18:26:45`. Push TPBank đến lúc `18:27:18`. Khi người dùng mở Sổ Chi Tiêu lại lúc `18:28:26`, dịch vụ kết nối lại và app đăng thông báo trong cùng giây. Đối chiếu mã nội bộ cho thấy thông báo đó ứng với đúng một giao dịch TPBank đã được phân loại. Trên Vivo, thẻ Sổ Chi Tiêu đang mở khóa tại lúc kiểm tra và đã được khóa lại trong đa nhiệm.

Sau khi khóa lại, đã bấm nút dọn đa nhiệm lúc danh sách chỉ có app dự án. Tiến trình và listener vẫn chạy. Một thông báo giả lập mới được tiếp nhận ngay khi chỉ mở app nguồn, chưa mở lại Sổ Chi Tiêu. Lần kiểm chứng sau khi khóa dùng nguồn giả lập.
