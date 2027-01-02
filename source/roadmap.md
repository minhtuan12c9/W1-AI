# Lộ trình triển khai ứng dụng Android

Theo dõi theo mã trong [yêu cầu chức năng](requirements.md) và đối chiếu tiêu chí `F*` trong [đặc tả gốc](../docs/AI_Finance_Assistant_Project_Spec.md). Bản đầu dùng Android, Kotlin, Jetpack Compose và lưu trữ trên thiết bị. Bắt đầu với một mô-đun Gradle sau khi kiểm tra môi trường.

## Trạng thái hiện tại

- Đã ghi yêu cầu, công thức đối chiếu từ ảnh và lộ trình review.
- Chủ dự án đã review bản FE gồm chín trang. Xem [giao diện Android](FE/README.md) để mở từng trang và xem cách build.
- G0 đã chạy luồng thông báo hệ thống trên máy ảo API 35 và đang chờ chủ dự án thử. G1–G5 theo dõi phần tích hợp và nghiệm thu ứng dụng.

## Các giai đoạn và mốc review

| Mốc | Trạng thái | Phạm vi và việc cần hoàn thành | Chủ dự án review |
| --- | --- | --- | --- |
| G0 · Nền tảng và thử thông báo | Chờ review | APP-04, APP-05. Build hai APK debug. Kiểm tra nguồn phát riêng, listener Android, danh sách chờ và nút chọn nhanh khi app ở nền trên emulator. | Thử trên máy ảo đã cài. Bấm **Ăn uống** hoặc **Mua sắm** từ thông báo `25.000 đ` rồi mở Giao dịch. Việc thử trên điện thoại thật thuộc lượt kiểm chứng thiết bị. |
| G1 · Kiểm chứng nguồn ngân hàng | Chờ review | APP-04, APP-05. Đã xác minh TPBank Mobile `10.12.71`, gói `com.tpb.mb.gprsandroid`, trên Vivo API 37. Bản sửa đọc lại push thật và đưa một khoản vào Chờ phân loại. Xem [kiểm chứng TPBank](BE/tpbank.md). | Chủ dự án chọn danh mục cho khoản thật hiện có. Khi có push mới, đánh giá thời gian xuất hiện của banner và kiểm tra khoản vào Giao dịch. |
| G2 · Ngân sách và nhập tay | Đang làm | APP-01, APP-02, APP-03. Đã nối giao dịch thủ công, ngân sách, dự kiến ngày và phân bổ nhóm với kho cục bộ. Việc chuyển sang Room thuộc giai đoạn hoàn thiện lưu trữ. | Nhập `6.000.000 đ`, `2.800.000 đ`, `900.000 đ` và kiểm tra app tính ra `2.300.000 đ`. Nhập mẫu năm ngày, đối chiếu `980.000 đ`, `2.720.000 đ` và `−430.000 đ`. Sửa, xóa hoặc đổi nhóm một giao dịch và mở lại app để kiểm tra. |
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
| Review FE · APP-01–APP-06, APP-08 | Chủ dự án đã thử và xác nhận giao diện ổn. Xem [danh sách màn hình](FE/README.md). | Build APK debug và lint thành công. Đã mở chín màn hình, thử phân loại, nhập tay và đối chiếu số tiền trên emulator Android 15, API 35. |
| G0 · APP-04, APP-05 | Bổ sung app phát mẫu độc lập và nút chọn nhanh trên thông báo hệ thống. | Build và lint hai module thành công. Trên emulator API 35, hai khoản `25.000 đ` hiện đúng trong lịch sử sau khi chọn **Ăn uống** và **Mua sắm**. Đã kiểm tra mở bảng chọn qua **Khác…**, để sau và khởi động lại tiến trình. Ngân sách giảm từ `2.720.000 đ` xuống `2.670.000 đ` sau hai lần chọn. |
| G0 · Thử trên điện thoại Vivo | Tái hiện mất kết nối sau khi trình dọn đóng tiến trình. Thêm yêu cầu nối lại listener khi mở app hoặc khi nhận callback mất kết nối. Khóa thẻ Sổ Chi Tiêu trong đa nhiệm trên máy thử. | Build và lint thành công. Chụp được banner hệ thống `25.000 đ` có ba nút khi Sổ Chi Tiêu ở nền trên điện thoại API 37. Bấm **Ăn uống** trên banner và xác nhận đúng một khoản mẫu `25.000 đ` được lưu với danh mục tương ứng. |
| G1 · TPBank Mobile | Đối chiếu ảnh và push thật. Sửa quy tắc `Số GD` theo mã có chữ và số, chuyển parser thuần Kotlin vào `source/BE`. | Build và lint debug thành công. Đối chiếu tám ca tổng hợp và push thật trên Vivo. Bản cài lại nhận đúng một khoản khớp `PS` và đăng thông báo chọn nhanh. |
| G1–G2 · Thiết lập lần đầu, QR và phân bổ khoản thu | Hoàn thiện hướng dẫn cài sạch, đọc `PS` theo dấu, lưu cấu hình sổ và phân bổ tiền vào tại BE. | Vivo đã xác nhận hai push thật, giữ khoản QR đúng một lần và đăng hai nút chọn nhóm cho khoản thu. Máy ảo kiểm tra hướng dẫn hiển thị một lần và khoản thu mẫu cộng đúng nhóm sau khi mở lại. |
