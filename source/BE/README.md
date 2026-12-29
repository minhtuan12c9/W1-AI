# Nghiệp vụ và dữ liệu Android

Thư mục này dành cho mô hình giao dịch VND, tiếp nhận thông báo đã được cấp quyền, parser, chống trùng, lưu trữ và gợi ý danh mục. BE ở đây là tầng dữ liệu và nghiệp vụ chạy trên thiết bị. Xem luồng PoC và tiêu chí kiểm thử trong [đặc tả](../../docs/AI_Finance_Assistant_Project_Spec.md).

Bản debug đưa [parser TPBank](src/main/kotlin/vn/so/chitieu/bank/TpBankTransfer.kt) vào cùng APK Android. Parser xử lý định dạng ngân hàng và trả số tiền cùng số giao dịch cho tầng tiếp nhận. Dịch vụ Android nhận thông báo, lưu vào kho cục bộ và phát banner. Compose hiển thị giao dịch và nhận thao tác chọn danh mục. Xem [kết quả thử TPBank](tpbank.md).
