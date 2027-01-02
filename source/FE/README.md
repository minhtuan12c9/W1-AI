# Sổ Chi Tiêu · Giao diện Android

Bản FE dùng Kotlin và Jetpack Compose trong một mô-đun `app`. Màu xanh rêu, nền kem và sắc cam đất giúp làm nổi các khoản và nhóm chi. Giao diện có chuyển cảnh nhẹ và thanh tiến độ ngân sách có animation. **Sổ Chi Tiêu** là tên hiển thị tạm để review bản FE.

## Màn hình

| Trang | Tài liệu |
| --- | --- |
| Tổng quan | [dashboard](app/src/main/java/vn/so/chitieu/screens/dashboard/README.md) |
| Giao dịch | [transactions](app/src/main/java/vn/so/chitieu/screens/transactions/README.md) |
| Thêm và sửa giao dịch | [transactioneditor](app/src/main/java/vn/so/chitieu/screens/transactioneditor/README.md) |
| Chờ phân loại | [pending](app/src/main/java/vn/so/chitieu/screens/pending/README.md) |
| Ngân sách | [budget](app/src/main/java/vn/so/chitieu/screens/budget/README.md) |
| Chỉnh ngân sách | [budgeteditor](app/src/main/java/vn/so/chitieu/screens/budgeteditor/README.md) |
| Theo dõi hằng ngày | [daily](app/src/main/java/vn/so/chitieu/screens/daily/README.md) |
| Cài đặt | [settings](app/src/main/java/vn/so/chitieu/screens/settings/README.md) |
| Thiết lập theo dõi | [onboarding](app/src/main/java/vn/so/chitieu/screens/onboarding/README.md) |

Mỗi thư mục trang chứa tệp Kotlin và README với thao tác review. Thiết kế dùng chung nằm trong `ui/`. [BE trên thiết bị](../BE/README.md) quản lý phát hiện biến động TPBank, phân bổ và lưu dữ liệu. **Thiết lập theo dõi** mở một lần sau khi cài mới hoặc xóa dữ liệu. Có thể mở lại từ **Cài đặt**. Người dùng vẫn nhập tay khi bỏ qua bước cấp quyền.

## Build và mở trên thiết bị

Từ `source/FE`, dùng JDK 17 hoặc 21, Android SDK Platform 35 và Build Tools 34.0.0. Đặt `ANDROID_HOME` tới thư mục SDK hoặc khai báo `sdk.dir` trong `local.properties` trên máy. Gradle Wrapper cố định Gradle 8.9.

```powershell
.\gradlew.bat :app:assembleDebug :fixture:assembleDebug :app:lintDebug :fixture:lintDebug
```

APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Có thể dùng VS Code để sửa mã và chạy các lệnh build. Android SDK và `adb` quản lý máy ảo và cài APK.

```powershell
adb devices
# Nếu đang kết nối đúng một thiết bị Android hoặc emulator:
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r fixture/build/outputs/apk/debug/fixture-debug.apk
```

Máy hiện tại đã có Android SDK và máy ảo `SoChiTieu_API35` trong thư mục `.android-tools/` của FE. Khi muốn mở máy ảo với cửa sổ để review, chạy từ `source/FE` sau khi dừng phiên headless nếu phiên đó vẫn còn chạy.

```powershell
$env:ANDROID_HOME = (Resolve-Path .\.android-tools\sdk).Path
$env:ANDROID_USER_HOME = (Resolve-Path .\.android-tools\android-user).Path
$env:ANDROID_AVD_HOME = (Resolve-Path .\.android-tools\avd).Path
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd SoChiTieu_API35 -gpu software
```

## Luồng nên review

1. Mở **Tổng quan**. Với bộ mẫu mới, ngân sách chi còn `2.720.000 đ` và dành tiết kiệm `2.300.000 đ`.
2. Mở **Thiết lập theo dõi**. Bật quyền đọc thông báo cho **Sổ Chi Tiêu** và cấp quyền nhắc phân loại. Trong bản debug, bấm **Thử giao dịch mẫu** rồi chọn **Gửi thanh toán 25.000 đ** hoặc **Gửi mẫu tiền vào 2.000 đ**. Mở bảng thông báo Android nếu thông báo chưa hiện nổi.
3. Bấm **Ăn uống** hoặc **Mua sắm** ngay trên thông báo của Sổ Chi Tiêu. Mở **Giao dịch** để thấy dòng **Thanh toán giả lập** đúng số tiền và danh mục. Từ bộ mẫu mới, ngân sách còn `2.695.000 đ`. Chọn **Khác…** trên thông báo sẽ mở bảng chọn trong app. Nếu bỏ qua thông báo, khoản đó vẫn nằm ở **Chờ phân loại**.
4. Mở **Ngân sách → Theo dõi hằng ngày**, xem số liệu mẫu ngày `24/06/2026`. Thử chỉnh dự kiến của một nhóm rồi sửa hoặc xóa một giao dịch.
5. Với tiền vào, chọn **Nhu cầu bắt buộc** hoặc **Chi tiêu cá nhân**. Dòng **Đã cộng vào nhóm** trong ngân sách hiển thị khoản đã phân bổ. Có thể mở giao dịch để đổi nhóm. Mẫu chỉ đi kèm bản debug.

## Kết quả kiểm tra trên máy

- `:app:assembleDebug` và `:app:lintDebug` hoàn tất. Chữ ký debug của APK được xác minh bằng `apksigner`.
- Kiểm tra trên emulator AOSP Android 15, API 35, cấu hình Pixel 6. Đã mở đủ chín màn hình, kiểm tra bảng chọn danh mục, đối chiếu số liệu hai nhóm và xác nhận số dư cập nhật sau phân loại và nhập tay.
- G0 đã cài cả hai APK lên cùng emulator. Khi Sổ Chi Tiêu ở nền, đã gửi giao dịch từ app mẫu, chọn **Ăn uống** từ bảng thông báo và xác nhận lịch sử hiện đúng khoản `25.000 đ`. Ngân sách còn `2.695.000 đ` và vẫn đúng sau khi khởi động lại tiến trình app. Ảnh thử luồng nằm trong `app/build/review/`.
- Với khoản mẫu thứ hai, **Khác…** mở đúng bảng chọn. Bấm **Để sau** giữ giao dịch trong hàng chờ. Sau đó chọn **Mua sắm** từ thông báo để thấy khoản đã phân loại trong lịch sử và ngân sách còn `2.670.000 đ`.
- Trên điện thoại Vivo của chủ dự án (API 37), luồng đã hiện banner `25.000 đ` với ba nút khi Sổ Chi Tiêu ở nền và ứng dụng phát mẫu đang ở trước. Kênh **Chọn nhanh danh mục** có **Thông báo nổi** bật. Quan sát trước khi sửa cho thấy trình dọn của Vivo đã đóng tiến trình và không còn dịch vụ nhận thông báo, dù quyền vẫn bật. Trên máy này, thẻ Sổ Chi Tiêu đã được **Khóa** trong đa nhiệm để giữ khi dùng nút dọn. Khi người dùng mở lại bản debug hoặc Android báo listener mất kết nối, app yêu cầu nối lại nếu quyền còn được cấp, rồi đọc các thông báo mẫu vẫn còn hiệu lực. Sau **Buộc dừng** từ cài đặt Android, mở app lại trước khi thử.
- Ảnh chụp thực tế nằm tại `app/build/review/`, gồm Tổng quan, Chọn danh mục, Ngân sách và Theo dõi hằng ngày.

Xem [yêu cầu](../requirements.md) và [lộ trình](../roadmap.md) để theo dõi phần tích hợp còn lại.
