# Yêu cầu chức năng ứng dụng Android

Tài liệu này mô tả luồng ghi nhận giao dịch, hai bảng ngân sách của chủ dự án và thông báo tổng kết hằng ngày. Dùng mã `APP-*` để theo dõi yêu cầu trong [lộ trình triển khai](roadmap.md). Các mã `F01`–`F10` trong [đặc tả gốc](../docs/AI_Finance_Assistant_Project_Spec.md) vẫn áp dụng. Các điểm cần chốt trước khi viết nghiệp vụ được ghi ở cuối tài liệu.

## Yêu cầu và điều kiện nghiệm thu

| Mã | Yêu cầu | Điều kiện nghiệm thu |
| --- | --- | --- |
| APP-01 | Thiết lập kỳ ngân sách | Nhập tiền đầu kỳ và hạn mức của hai nhóm **Nhu cầu bắt buộc**, **Chi tiêu cá nhân**. App tự tính phần dành tiết kiệm. Báo lỗi nếu tổng phân bổ vượt tiền đầu kỳ. Dữ liệu còn sau khi mở lại app. |
| APP-02 | Ghi chép và phân loại thủ công (F02, F07) | Thêm, xem, lọc, sửa, chuyển nhóm và xóa giao dịch khi ngoại tuyến. Mỗi danh mục chi thuộc một nhóm. Mọi thay đổi cập nhật ngày và kỳ liên quan. |
| APP-03 | Theo dõi dự kiến và thực chi (F07, F08) | Hiển thị theo ngày và nhóm các số dự kiến, thực chi theo danh mục, còn lại trong kỳ và chênh lệch so với dự kiến. Tổng kỳ khớp bộ số mẫu bên dưới, kể cả khi chênh lệch âm. |
| APP-04 | Cấp quyền và nhận diện giao dịch (F01, F03, F04) | Khi mở lần đầu, hướng dẫn cấp quyền gửi, đọc thông báo, bật nguồn ngân hàng và cấu hình banner/chạy nền theo máy. Có thể bỏ qua để nhập tay. Chỉ xử lý nguồn đã bật và mẫu hợp lệ, kể cả khi TPBank chỉ gửi một push có dòng `PS` cho thanh toán QR. |
| APP-05 | Chọn nhanh và xử lý giao dịch chờ (F05, F06) | Lưu giao dịch hợp lệ vào danh sách chờ trước khi nhắc. Khoản chi chọn danh mục. Khoản tiền vào chọn nhóm **Nhu cầu bắt buộc** hoặc **Chi tiêu cá nhân** và chỉ cộng vào nhóm sau khi xác nhận. Bỏ qua lời nhắc vẫn thấy giao dịch chờ. Sự kiện lặp và thao tác bấm lặp hay hết hiệu lực không tạo khoản mới hoặc ghi đè bản sửa mới hơn. |
| APP-06 | Tổng kết hằng ngày theo giờ tự chọn | Bật, đổi giờ hoặc tắt nhắc trong cài đặt. Theo giờ địa phương, gửi tối đa một tổng kết cho mỗi ngày. Hiển thị thực chi hôm nay, số còn lại trong kỳ và chênh lệch so với dự kiến cho từng nhóm và toàn bộ hai nhóm. Chạm thông báo mở chi tiết ngày tương ứng. |
| APP-07 | Ngưỡng ngân sách và gợi ý danh mục (F08, F09) | Cảnh báo ngưỡng cấu hình cho kỳ hoặc danh mục, mỗi ngưỡng chỉ nhắc một lần trong phạm vi áp dụng. Gợi ý trên thiết bị dựa vào lựa chọn đã xác nhận và luôn cho người dùng chọn lại. |
| APP-08 | Kiểm soát và bảo vệ dữ liệu (F10) | Xuất CSV tới vị trí người dùng chọn, đặt lại lịch sử gợi ý hoặc xóa dữ liệu app. Mặc định ẩn số tiền trên màn hình khóa và không lưu nội dung thông báo ngân hàng gốc. |

## Logic ngân sách từ hai ảnh

### Bảng Ngân sách tháng

| Trường | Cách xác định | Ví dụ |
| --- | --- | ---: |
| Tiền đầu kỳ | Người dùng nhập | 6.000.000 đ |
| Hạn mức Nhu cầu bắt buộc | Người dùng nhập | 2.800.000 đ |
| Hạn mức Chi tiêu cá nhân | Người dùng nhập | 900.000 đ |
| Tiết kiệm dự kiến của kỳ | Tiền đầu kỳ trừ hai hạn mức | 2.300.000 đ |

Lưu số tiền bằng số nguyên VND. Hạn mức có thể bằng 0. Phần dành tiết kiệm được tính lại khi sửa tiền đầu kỳ hoặc hạn mức. Khoản này là mục tiêu phân bổ khi lập ngân sách.

### Bảng Theo dõi hằng ngày

- **Nhu cầu bắt buộc** gồm Ăn uống, Nhà ở, Xăng xe và Internet theo bảng mẫu.
- **Chi tiêu cá nhân** gồm Đi chơi, Mua sắm, Cafe, Giải trí và Khác theo bảng mẫu.
- **Dự kiến trong ngày** là số tiền dự kiến chi của từng nhóm. Hai mức `80.000 đ` và `30.000 đ` là dữ liệu ví dụ, không phải mặc định cố định.

| Chỉ số | Công thức |
| --- | --- |
| Tổng chi trong ngày của một nhóm | Tổng các khoản chi theo danh mục của nhóm trong ngày. Hoàn tiền đã liên kết điều chỉnh chi ròng theo ngày hoàn tiền. |
| Còn lại trong kỳ của một nhóm tại một ngày | Hạn mức đầu kỳ của nhóm cộng các khoản thu đã phân bổ vào nhóm đến hết ngày đó, rồi trừ tổng chi của nhóm trong cùng thời gian. Có thể âm khi chi vượt số tiền khả dụng. |
| Chênh lệch so với dự kiến trong ngày của một nhóm | Dự kiến ngày của nhóm trừ thực chi trong ngày của nhóm. Số âm nghĩa là chi vượt dự kiến. |
| Tổng chi và tổng còn lại | Cộng giá trị tương ứng của hai nhóm. Tổng còn lại trong bảng theo dõi là số dư **ngân sách chi**, gồm hai nhóm chi. |
| Chênh lệch chung trong ngày và lũy kế kỳ | Cộng chênh lệch của hai nhóm để có số của ngày. Cộng các chênh lệch ngày đã có kế hoạch để có số lũy kế, kèm trạng thái thiếu dự kiến nếu chưa đủ dữ liệu. |

Trong ảnh, cột **Tiết kiệm được** dùng công thức `dự kiến − thực chi`. Dùng nhãn **Chênh lệch so với dự kiến** trong app để tách chỉ số này khỏi phần **Tiết kiệm dự kiến của kỳ**. Chuyển nội bộ và thu nhập không cộng vào hai nhóm chi. Khoản chi đã xác định nhưng còn chờ phân loại hiển thị riêng, vẫn xuất hiện trong tổng chi chung theo đặc tả gốc và chỉ trừ vào hạn mức của nhóm sau khi xác nhận nhóm.

### Bộ số đối chiếu từ ảnh

Giả sử năm ngày có dự kiến là `80.000 đ/ngày` cho Nhu cầu bắt buộc và `30.000 đ/ngày` cho Chi tiêu cá nhân. Mọi giá trị trong bảng tính theo VND.

| Ngày | Chi bắt buộc | Chi cá nhân | Tổng chi ngày | Còn lại hai nhóm cuối ngày | Chênh lệch ngày |
| --- | ---: | ---: | ---: | ---: | ---: |
| 20/06/2026 | 76.000 | 64.000 | 140.000 | 3.560.000 | −30.000 |
| 21/06/2026 | 60.000 | 417.000 | 477.000 | 3.083.000 | −367.000 |
| 22/06/2026 | 0 | 117.000 | 117.000 | 2.966.000 | −7.000 |
| 23/06/2026 | 70.000 | 46.000 | 116.000 | 2.850.000 | −6.000 |
| 24/06/2026 | 130.000 | 0 | 130.000 | 2.720.000 | −20.000 |

Sau ngày 24/06, tổng chi là `980.000 đ`, còn `2.464.000 đ` cho Nhu cầu bắt buộc và `256.000 đ` cho Chi tiêu cá nhân. Tổng dự kiến của năm ngày là `550.000 đ`, cho chênh lệch lũy kế `−430.000 đ`.

## Trải nghiệm chọn nhanh sau khi thanh toán

1. Khi thông báo ngân hàng đã bật cho biết giao dịch thành công, app kiểm tra mẫu, số tiền và trùng lặp, rồi lưu giao dịch chờ.
2. App gửi thông báo **Bạn vừa thanh toán 25.000 đ cho việc gì?**. Phương án cho MVP là thông báo Android nổi khi thiết bị và cài đặt cho phép, với hai danh mục phù hợp và nút **Khác**. Vị trí và cách hiển thị do Android quyết định theo thiết kế trong đặc tả gốc.
3. Bấm **Ăn uống** hoặc **Mua sắm** xác nhận danh mục ngay. Bấm **Khác** hoặc nội dung thông báo mở bảng chọn ở giữa màn hình trong app, với danh sách đầy đủ. Hành động mở bảng chọn giữ giao dịch ở trạng thái chờ đến khi người dùng chọn.
4. Sau khi xác nhận, giao dịch có mặt trong lịch sử và tính vào nhóm tương ứng. Nếu thông báo không nổi, người dùng vẫn phân loại được trong danh sách chờ của app.

## Thông báo tổng kết hằng ngày

Với giờ đã chọn là `23:00`, ví dụ nội dung cho ngày 20/06 có thể hiển thị như sau.

> Hôm nay chi 140.000 đ. Ngân sách chi còn 3.560.000 đ. Vượt dự kiến 30.000 đ.
>
> Nhu cầu bắt buộc chi 76.000 đ, còn 2.724.000 đ, dưới dự kiến 4.000 đ.
>
> Chi tiêu cá nhân chi 64.000 đ, còn 836.000 đ, vượt dự kiến 34.000 đ.

Chi tiết ngày hiển thị chênh lệch lũy kế, khoản chờ phân loại nếu có và phần dành tiết kiệm lúc lập kỳ. Giao dịch phát sinh sau giờ gửi vẫn cập nhật chi tiết ngày trong ứng dụng. Thông báo hiển thị khi quyền và trạng thái hệ thống cho phép. Các trường hợp đổi giờ, khởi động lại, đổi múi giờ và lịch bị trễ cần thử trên thiết bị thật, ghi thời điểm thực tế vào bằng chứng nghiệm thu.

## Điểm cần chủ dự án xác nhận

| Điểm cần chốt | Phương án đề xuất để lên kế hoạch |
| --- | --- |
| Ranh giới kỳ | Ảnh theo dõi từ 20/06 đến 20/07. Cho chọn ngày bắt đầu và kết thúc kỳ, mặc định theo tháng dương lịch. Mỗi ngày chỉ thuộc một kỳ. |
| Dự kiến ngày còn trống | Cho đặt mức theo nhóm và sửa riêng từng ngày. Khi chưa có dự kiến, vẫn trừ thực chi khỏi số còn lại và hiện **Chưa có dự kiến** ở chênh lệch, kể cả khi ngày đó chưa phát sinh chi. |
| Cột Bonus | Cột này trống trong mẫu, chưa suy ra được công thức. Để ngoài công thức ngân sách cho đến khi biết ý nghĩa và cách tính. |
| Nút Thanh toán | Xác định đây là nút của danh mục nào và thuộc nhóm nào trước khi đưa vào danh sách mặc định. Trong ví dụ hiện tại, **thanh toán** mô tả sự kiện và **Ăn uống** hoặc **Mua sắm** là danh mục. |
| Tiết kiệm thực tế | Yêu cầu hiện có tính phần phân bổ và chênh lệch so với dự kiến. Cần quy tắc riêng nếu muốn theo dõi số thực đã chuyển vào quỹ tiết kiệm. |
