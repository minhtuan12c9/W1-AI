# Kiểm chứng nguồn TPBank Mobile

## Mẫu và phạm vi

Thiết bị thử là Vivo API 37, cài TPBank Mobile `10.12.71` với gói `com.tpb.mb.gprsandroid`. Tin biến động có các trường `PS`, `SD`, `SD khả dụng`, `ND` và `Số GD`. `PS` âm ghi nhận khoản chi chờ, gồm chuyển khoản và thanh toán QR. `PS` dương ghi nhận khoản thu chờ phân bổ. Bộ nhận diện dùng mẫu biến động và số giao dịch thay cho câu chữ tùy ý trong `ND`. Tin **Giao dịch thành công** thiếu số tiền không tạo khoản thứ hai.

Ví dụ tổng hợp từ cấu trúc đã quan sát. Tất cả giá trị dưới đây là giả lập.

```text
(TPBank):
PS: -25.000 VND
SD: 3.000.000 VND
SD khả dụng: 3.000.000 VND
ND: chuyen tien
Số GD: 123X000000000001
```

## Xử lý trên thiết bị

- Chỉ xét thông báo do đúng gói TPBank phát sau khi người dùng bật nguồn. Bỏ qua OTP, giao dịch lỗi, mẫu thiếu dữ kiện và thông báo tổng hợp. `PS` cho biết số tiền và chiều tiền. Các trường `SD` là số dư.
- Lưu số tiền VND, ngày nhận trên điện thoại, nguồn TPBank và dấu vân tay SHA-256 của số giao dịch. Nội dung thông báo, ghi chú chuyển tiền, thông tin tài khoản và số giao dịch gốc không được lưu trong app. Thông báo TPBank gốc vẫn thuộc quyền quản lý của Android và TPBank.
- Khoản chi giữ các nút chọn danh mục. Khoản thu có nút **Nhu cầu bắt buộc** và **Chi tiêu cá nhân**. Chọn một nhóm cộng đúng một lần vào số tiền khả dụng của nhóm trong kỳ chứa ngày giao dịch. Phần tiền đầu kỳ và tiết kiệm dự kiến giữ nguyên. Nếu người dùng chưa chọn, tiền vẫn nằm ở Chờ phân loại.

## Thử trên Vivo

1. Mở **Sổ Chi Tiêu → Cài đặt → Thiết lập theo dõi**, bật **TPBank Mobile** và giữ quyền đọc thông báo, quyền nhắc phân loại.
2. Khi có khoản chuyển đi, thanh toán QR hoặc tiền vào, để nguyên thông báo TPBank và kiểm tra Sổ Chi Tiêu hiển thị đúng số tiền. Nếu chưa thấy banner, kiểm tra bảng thông báo và danh sách chờ.
3. Chọn danh mục hoặc nhóm nhận tiền. So khoản trong **Giao dịch** với `PS` và ngày nhận. Với tiền vào, kiểm tra dòng **Đã cộng vào nhóm** trong ngân sách của kỳ chứa giao dịch. Khi trình lắng nghe kết nối lại, số giao dịch lặp phải giữ nguyên kết quả.

## Kết quả kiểm chứng với push thật

- Trên Vivo, lần đầu bộ nhận diện bỏ qua push thật vì quy tắc từ ảnh dự kiến `Số GD` có dấu `/`. Push thực tế dùng mã có chữ và số. [Parser trong BE](src/main/kotlin/vn/so/chitieu/bank/TpBankTransfer.kt) đã cập nhật theo mẫu thật. Các giá trị nhận dạng thật được giữ ngoài tài liệu và repo.
- Build và lint debug thành công. Đã chạy tám ca tổng hợp và đối chiếu trực tiếp bộ nhận diện với push còn trên Vivo. Bản đã sửa đọc lại push đó, lưu một khoản có số tiền khớp `PS` và đăng thông báo chọn nhanh. Sau khi kết nối lại listener với cùng push, app vẫn chỉ có một khoản.
- Khoản thực tế được giữ ở **Chờ phân loại** để chủ dự án tự chọn danh mục. Push được đọc lại sau khi cập nhật, nên cần một push mới để đánh giá thời gian banner từ lúc chuyển khoản ở bản này.

## Độ ổn định khi Vivo dọn đa nhiệm

Trong lần thử sau bản cập nhật giao diện, nhật ký Vivo cho thấy trình dọn đóng tiến trình lúc `18:26:45`. Push TPBank đến lúc `18:27:18`. Khi người dùng mở Sổ Chi Tiêu lại lúc `18:28:26`, dịch vụ kết nối lại và app đăng thông báo trong cùng giây. Đối chiếu mã nội bộ cho thấy thông báo đó ứng với đúng một giao dịch TPBank đã được phân loại. Trên Vivo, thẻ Sổ Chi Tiêu đang mở khóa tại lúc kiểm tra và đã được khóa lại trong đa nhiệm.

Sau khi khóa lại, đã bấm nút dọn đa nhiệm lúc danh sách chỉ có app dự án. Tiến trình và listener vẫn chạy. Một thông báo giả lập mới được tiếp nhận ngay khi chỉ mở app nguồn, chưa mở lại Sổ Chi Tiêu. Lần kiểm chứng sau khi khóa dùng nguồn giả lập.

## Mẫu QR và tiền vào

- Đối chiếu hai push thực tế còn trên Vivo. Cả `PS` âm của khoản QR và `PS` dương của tiền vào được đọc đúng. Khoản QR đã có trong sổ và vẫn chỉ xuất hiện một lần sau cập nhật. Push tiền vào tạo đúng một giao dịch chờ và đăng cả hai nút chọn nhóm. Việc chọn nhóm cho khoản thật để chủ dự án quyết định.
- Máy ảo API 35 đã kiểm tra trạng thái cài sạch, bỏ qua thiết lập và mở lại. Một khoản mẫu `+2.000 đ` đã được phân bổ từ bảng thông báo, cập nhật số còn lại và giữ nguyên nhóm sau khởi động lại. Các phép tính thử thêm đã kiểm tra khoản chờ, đổi nhóm, ngày ngoài kỳ và xóa khoản thu.
- Build debug và lint hoàn tất. Mã Kotlin của bản release cũng đã biên dịch. Ứng dụng phát mẫu vẫn chỉ dành cho debug.

### Mất thông báo tiền vào sau khi đóng ứng dụng trên Vivo

Nhật ký thiết bị ghi `single-cleaner` dừng tiến trình Sổ Chi Tiêu lúc `11:09:09`. TPBank đăng push mới lúc `11:09:58`. Push tiền vào đó còn trong Android và chưa có trong sổ trước khi mở lại app. Khi mở Sổ Chi Tiêu, app đọc bù được push, ghi đúng một khoản vào danh sách chờ và đăng lại hai nút phân bổ.

Thẻ Sổ Chi Tiêu vẫn có biểu tượng khóa sau lần kiểm tra. Bấm **Dọn tất cả** với thẻ đã khóa giữ nguyên tiến trình và kết nối đọc thông báo. Việc trình dọn dừng riêng Sổ Chi Tiêu có thể làm mất kết nối cho tới khi Android khởi động lại dịch vụ hoặc người dùng mở lại app. Phải còn thông báo gốc để app đọc bù.

### Vuốt thẻ Sổ đang mở khóa với chế độ cho phép dùng pin ngầm

- Trên Vivo, đã đổi riêng Sổ Chi Tiêu từ **Kiểm soát pin thông minh** sang **Cho phép sử dụng pin ngầm** trong **Thông tin ứng dụng → Sử dụng pin → Kiểm soát pin dưới nền**. Đã bỏ khóa thẻ đa nhiệm.
- Sau hai lần nhật ký ghi nhận `single-cleaner`, Android tự khởi động lại dịch vụ đọc thông báo sau khoảng 1 giây và 10 giây. Ở lượt gửi mẫu sau khi dịch vụ đã chạy lại, thẻ Sổ vẫn vắng khỏi đa nhiệm. Sổ đăng thông báo tiền vào 2.000 đ có hai nút phân bổ và lưu đúng một khoản chờ.
- Đã thấy banner tiền vào mẫu khi ứng dụng nguồn ở trước màn hình. Lượt quan sát banner vẫn còn thẻ Sổ trong đa nhiệm. Việc hiện banner khi push đến đúng lúc dịch vụ đang khởi động lại và luồng TPBank thật với cấu hình này còn chờ kiểm chứng.
