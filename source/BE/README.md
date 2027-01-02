# Nghiệp vụ và dữ liệu Android

Thư mục này dành cho mô hình giao dịch VND, tiếp nhận thông báo đã được cấp quyền, parser, chống trùng, lưu trữ và gợi ý danh mục. BE ở đây là tầng dữ liệu và nghiệp vụ chạy trên thiết bị. Xem luồng PoC và tiêu chí kiểm thử trong [đặc tả](../../docs/AI_Finance_Assistant_Project_Spec.md).

Gradle đưa tầng BE vào cùng APK Android. [Parser TPBank](src/main/kotlin/vn/so/chitieu/bank/TpBankTransfer.kt) xác định số tiền, chiều tiền và số giao dịch. Dịch vụ Android nhận thông báo và phát banner. [Kho cục bộ](src/main/kotlin/vn/so/chitieu/notifications/LedgerStore.kt) giữ các mã chống trùng hiện có, giao dịch, phân bổ khoản thu, ngân sách, kế hoạch ngày và tùy chọn. [Mô hình sổ](src/main/kotlin/vn/so/chitieu/demo/DemoLedger.kt) tính số còn lại từng nhóm. Compose hiển thị số liệu, hướng dẫn cấp quyền và chuyển lựa chọn người dùng cho BE.

Kho hiện tại dùng SharedPreferences trên thiết bị. Dữ liệu đã lưu của PoC được giữ khi cập nhật APK. Xem [kết quả thử TPBank](tpbank.md).
