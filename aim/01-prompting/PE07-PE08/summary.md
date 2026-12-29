# PE07–PE08 — Tóm tắt ôn tập

**Yêu cầu.** So sánh độ sâu suy luận trên cùng tập đánh giá, chọn mức theo từng tuyến và chỉ tạo trace có thẻ khi cần kiểm toán.

**Đã làm.** Chia 10 ca P02 thành hai tuyến theo dạng đầu vào. Chạy Qwen3 với thinking tắt và bật cho từng ca, trước với template gốc rồi với prompt ngắn. Đo độ khớp đáp án, kết quả validator, token và thời gian. Khi bật audit, host ghi mã ca, tuyến, mức đã dùng và kết quả validator trong `<thinking>`. Thẻ `<answer>` chứa cùng JSON như luồng thường.

**Kết quả.** Đã chạy 40 lượt. Ở lượt gốc, độ khớp tốt nhất là 4/6 cho dòng dạng bảng và 2/4 cho dòng rút gọn hoặc câu hỏi mở. Cả hai tuyến cần người duyệt theo ngưỡng demo. [Báo cáo và kết quả từng ca](evidence.md)

**Điểm cần nhớ.** Validator kiểm cấu trúc và câu trích nguyên văn. Cần chấm theo đáp án để biết mô hình có chọn đúng tiêu chí hay trả `UNKNOWN` đúng lúc hay không.
