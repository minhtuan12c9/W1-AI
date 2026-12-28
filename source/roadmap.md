# Lộ trình triển khai ứng dụng Android

Theo dõi theo mã trong [yêu cầu chức năng](requirements.md) và đối chiếu tiêu chí `F*` trong [đặc tả gốc](../docs/AI_Finance_Assistant_Project_Spec.md). Bản đầu dùng Android, Kotlin, Jetpack Compose và lưu trữ trên thiết bị. Bắt đầu với một mô-đun Gradle sau khi kiểm tra môi trường.

## Trạng thái hiện tại

- Đã ghi yêu cầu, công thức đối chiếu từ ảnh và lộ trình review.
- Bản FE đã build APK debug và **chờ review** theo quyết định làm FE trước. Chín màn hình đã nối với dữ liệu mẫu và được kiểm tra trên emulator API 35. Xem [giao diện Android](FE/README.md) để mở từng trang và xem cách build.
- G0 còn cần kiểm chứng thông báo hệ thống và cấp quyền trên thiết bị. G1–G5 theo dõi phần tích hợp và nghiệm thu ứng dụng.

## Các giai đoạn và mốc review

| Mốc | Trạng thái | Phạm vi và việc cần hoàn thành | Chủ dự án review |
| --- | --- | --- | --- |
| G0 · Nền tảng và thử thông báo | Đang làm | APP-04, APP-05. Kiểm tra JDK, SDK, Gradle, `adb` và thiết bị. Tạo app Compose, APK debug và nguồn phát thông báo giả lập. Thử chọn danh mục khi app ở nền, khi tắt quyền và khi bỏ qua lời nhắc. | Cài và mở APK. Xem thông báo `25.000 đ`, thử chọn nhanh và ghi nhận cách nó hiển thị trên điện thoại. Ghi rõ phần nào chỉ dùng dữ liệu giả lập. |
| G1 · Kiểm chứng nguồn ngân hàng | Chưa bắt đầu | APP-04, APP-05. Sau G0, thử ít nhất một ứng dụng ngân hàng do chủ dự án đồng ý. Xác minh thiết bị, phiên bản Android và app ngân hàng, mẫu thông báo đủ dữ kiện và thao tác chọn nhanh. | Review kết quả nguồn thật và giới hạn quan sát được. Nếu mẫu thiếu dữ liệu hoặc quyền bị hạn chế, ghi lý do và quyết định có thử nguồn khác hay tiếp tục phần nhập tay. |
| G2 · Ngân sách và nhập tay | Chưa bắt đầu | APP-01, APP-02, APP-03. Xây lưu trữ Room, quản lý kỳ, nhóm và danh mục, nhập dự kiến ngày, giao dịch thủ công, màn hình tổng quan và theo dõi ngày. | Nhập `6.000.000 đ`, `2.800.000 đ`, `900.000 đ` và kiểm tra app tính ra `2.300.000 đ`. Nhập mẫu năm ngày, đối chiếu `980.000 đ`, `2.720.000 đ` và `−430.000 đ`. Sửa, xóa hoặc đổi nhóm một giao dịch và mở lại app để kiểm tra. |
| G3 · Kết nối ghi nhận tự động với ngân sách | Chưa bắt đầu | APP-02, APP-03, APP-04, APP-05. Nối nguồn đã kiểm chứng vào kho lưu trữ, chống trùng, danh sách chờ, xác nhận nhanh và tính lại số dư từng nhóm. Hoàn thiện trạng thái quyền và nguồn. | Chọn danh mục cho một giao dịch và xem tăng đúng nhóm. Thử thông báo trùng, hai giao dịch cùng số tiền, thao tác lặp, bỏ qua lời nhắc, khởi động lại app và tắt quyền. |
| G4 · Tổng kết theo giờ và hoàn thiện MVP | Chưa bắt đầu | APP-06, APP-07, APP-08. Thêm cài đặt giờ nhắc, chi tiết ngày, cảnh báo ngân sách, gợi ý danh mục tại chỗ, xuất CSV và chức năng xóa dữ liệu. | Chọn giờ sắp tới để thử. So thông báo với màn hình ngày, thử đổi hoặc tắt giờ, khởi động lại thiết bị, tắt quyền thông báo và kiểm tra nội dung khóa màn hình. Kiểm tra xuất CSV và xóa dữ liệu. |
| G5 · Kiểm thử và bàn giao APK | Chưa bắt đầu | APP-01–APP-08. Chạy kiểm thử hồi quy, đối chiếu `F01`–`F10`, kiểm tra cài APK và lưu dữ liệu khi cập nhật app. Ghi cách cài, quyền cần cấp, nguồn ngân hàng đã thử và giới hạn đã gặp. | Nhận APK để cài trên máy. Review đường dẫn bản build và biên bản nghiệm thu theo từng nhóm chức năng. |

G2 có thể tiếp tục sau khi G0 đạt yêu cầu nếu G1 đang chờ thiết bị hoặc nguồn ngân hàng. G3 cần kết quả G1 và dữ liệu, màn hình từ G2. Các điểm chưa rõ về kỳ và cột Bonus nằm ở [yêu cầu chức năng](requirements.md#điểm-cần-chủ-dự-án-xác-nhận).

## Cách cập nhật tiến độ sau mỗi lượt

1. Trước khi sửa, ghi mốc và mã yêu cầu đang làm. Dùng trạng thái **Chưa bắt đầu**, **Đang làm**, **Chờ review**, **Đã nghiệm thu** hoặc **Đang vướng** trong bảng.
2. Sau khi làm, ghi tính năng đã chạy, tệp cần review, lệnh kiểm thử cùng kết quả. Với thiết bị thật, ghi Android, thiết bị, phiên bản APK và nguồn thông báo. Dùng mẫu giả lập hoặc đã ẩn danh khi lưu minh chứng trong repo.
3. Khi đủ bằng chứng theo cột review, chuyển mốc sang **Chờ review**. Sau khi chủ dự án xác nhận, chuyển sang **Đã nghiệm thu**. Ghi riêng phần mới build, chạy giả lập hoặc đã thử trên thiết bị thật.
4. Nếu còn vướng, ghi rõ ảnh hưởng đến yêu cầu nào và việc nào có thể tiếp tục.

## Nhật ký triển khai

| Mốc và yêu cầu | Kết quả hoặc thay đổi | Minh chứng và phần còn thiếu |
| --- | --- | --- |
| Chuẩn bị tài liệu · APP-01–APP-08 | Đã mô tả logic hai bảng, thông báo chọn nhanh, tổng kết theo giờ và điều kiện review từng mốc. | Đối chiếu bộ số với hai ảnh. Kiểm thử Android sẽ bắt đầu ở G0. |
| Review FE · APP-01–APP-06, APP-08 | Chờ review. Bản xem thử có chín màn hình, điều hướng và thao tác với dữ liệu mẫu. Xem [danh sách màn hình](FE/README.md). | Build APK debug và lint thành công. Đã mở chín màn hình, thử phân loại, nhập tay và đối chiếu số tiền trên emulator Android 15, API 35. Còn tích hợp lưu trữ, thông báo hệ thống, nguồn ngân hàng và lịch gửi tổng kết. |
