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

Mỗi thư mục trang chứa tệp Kotlin và README với thao tác review. Thiết kế dùng chung nằm trong `ui/`. `demo/DemoLedger.kt` quản lý số liệu và thao tác của phiên xem thử. Sau khi kết thúc tiến trình app, dữ liệu quay về bộ mẫu ban đầu. Báo cáo và giờ nhắc hoạt động trong giao diện xem thử. Phần lưu trữ bền vững, gửi thông báo hệ thống và nhận thông báo ngân hàng đang chờ tích hợp.

## Build và mở trên thiết bị

Từ `source/FE`, dùng JDK 17 hoặc 21, Android SDK Platform 35 và Build Tools 34.0.0. Đặt `ANDROID_HOME` tới thư mục SDK hoặc khai báo `sdk.dir` trong `local.properties` trên máy. Gradle Wrapper cố định Gradle 8.9.

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Có thể dùng VS Code để sửa mã và chạy các lệnh build. Android SDK và `adb` quản lý máy ảo và cài APK.

```powershell
adb devices
# Nếu đang kết nối đúng một thiết bị Android hoặc emulator:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Máy hiện tại đã có Android SDK và máy ảo `SoChiTieu_API35` trong thư mục `.android-tools/` của FE. Khi muốn mở máy ảo với cửa sổ để review, chạy từ `source/FE` sau khi dừng phiên headless nếu phiên đó vẫn còn chạy.

```powershell
$env:ANDROID_HOME = (Resolve-Path .\.android-tools\sdk).Path
$env:ANDROID_USER_HOME = (Resolve-Path .\.android-tools\android-user).Path
$env:ANDROID_AVD_HOME = (Resolve-Path .\.android-tools\avd).Path
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd SoChiTieu_API35 -gpu software
```

## Luồng nên review

1. Mở **Tổng quan**. Kiểm tra ngân sách chi còn `2.720.000 đ`, dành tiết kiệm `2.300.000 đ` và một khoản mẫu chờ phân loại.
2. Mở **Chờ phân loại**. Thử **Khác…**, đóng bảng chọn rồi mở lại và chọn một danh mục. Kiểm tra lịch sử và hạn mức của nhóm vừa chọn.
3. Mở **Ngân sách → Theo dõi hằng ngày**, xem số liệu mẫu ngày `24/06/2026`. Thử chỉnh dự kiến của một nhóm rồi sửa hoặc xóa một giao dịch.
4. Mở **Cài đặt**, thử đổi giờ tổng kết, xem báo cáo và xuất CSV. Dùng **Khôi phục dữ liệu mẫu** để quay lại dữ liệu ban đầu.

## Kết quả kiểm tra trên máy

- `:app:assembleDebug` và `:app:lintDebug` hoàn tất. Chữ ký debug của APK được xác minh bằng `apksigner`.
- Kiểm tra trên emulator AOSP Android 15, API 35, cấu hình Pixel 6. Đã mở đủ chín màn hình, kiểm tra bảng chọn danh mục, đối chiếu số liệu hai nhóm và xác nhận số dư cập nhật sau phân loại và nhập tay.
- Ảnh chụp thực tế nằm tại `app/build/review/`, gồm Tổng quan, Chọn danh mục, Ngân sách và Theo dõi hằng ngày.

Xem [yêu cầu](../requirements.md) và [lộ trình](../roadmap.md) để theo dõi phần tích hợp còn lại.
