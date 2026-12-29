# PE07–PE08 — So sánh mức suy luận theo route

**Lần chạy** 2026-12-29T03:42:42.056983+00:00 · **Model** Qwen3-0.6B-Q8_0.gguf · **Runtime** llama.cpp b13792 Windows CPU.

Dùng 10 ca hồi quy cố định H01–H10 từ P02. Chia route theo cấu trúc input trước khi chấm, không dùng đáp án để định tuyến. Mỗi ca chạy một lần với thinking tắt và một lần với thinking bật. Giữ nguyên prompt, model, schema, seed, nhiệt độ và giới hạn đầu ra. Đây là so sánh trong cùng runtime, không quy đổi sang các mức effort của Claude. Tập P02 đã dùng trong quá trình phát triển.

## Chọn mức theo route

Trước khi chạy, ngưỡng chấp nhận của demo được đặt ở 100% đầu ra qua validator và ít nhất 75% khớp đáp án trong mỗi tuyến. Ưu tiên mức tắt nếu đạt ngưỡng, sau đó mới xét mức bật. Nếu cả hai không đạt, chuyển cho người duyệt. Khớp đáp án được tính bằng trạng thái và tập tiêu chí. Validator đã kiểm riêng ID, schema và các đoạn nguyên văn.

| Route | Mức | Qua validator | Khớp đáp án | Token sinh trung vị | Giây trung vị | Chọn |
|---|---|---:|---:|---:|---:|---|
| feature_row | off | 5/6 | 4/6 | 30.5 | 15.829 |  |
| feature_row | on | 6/6 | 4/6 | 193.5 | 23.751 |  |
| feature_row | Chuyển người duyệt | | | | | Không mức nào đạt ngưỡng |
| short_row_or_open_question | off | 3/4 | 1/4 | 21.5 | 15.391 |  |
| short_row_or_open_question | on | 4/4 | 2/4 | 193.5 | 23.828 |  |
| short_row_or_open_question | Chuyển người duyệt | | | | | Không mức nào đạt ngưỡng |

Trường reasoning riêng xuất hiện ở 0/10 ca mức tắt và 10/10 ca mức bật. Token là số token sinh do server báo. Thời gian là thời gian gọi loopback trên máy chạy benchmark, gồm cả xử lý prompt.

## Trace kiểm toán PE07

Luồng thường trả JSON đã validate. Chỉ khi yêu cầu audit, phần host bọc bản ghi ngắn có thể kiểm chứng trong `<thinking>` và JSON trong `<answer>`. Bản ghi chứa mã ca, route, cấu hình và quyết định validator. Nó là dấu vết quyết định của hệ thống. Chuỗi suy luận nội bộ của model không được lưu hoặc hiển thị.

Ca minh họa đã chạy là H10 ở mức on.

**Đầu ra thường**

```json
{"source_id": "Q17", "status": "UNKNOWN", "criteria": []}
```

**Khi bật audit**

```xml
<thinking>Ca H10. Tuyến short_row_or_open_question vì đầu vào không theo mẫu ba cột. Chế độ on. Validator đã chấp nhận ID nguồn Q17, trạng thái UNKNOWN và 0 trích đoạn.</thinking>
<answer>{"source_id": "Q17", "status": "UNKNOWN", "criteria": []}</answer>
```

## Kết quả từng ca

| Ca | Route | Mức | Validator | Khớp đáp án | Token | Giây | Dừng |
|---|---|---|---|---|---:|---:|---|
| H01 | feature_row | off | Đạt | Có | 31 | 16.827 | stop |
| H01 | feature_row | on | Đạt | Có | 194 | 24.845 | stop |
| H02 | feature_row | on | Đạt | Có | 192 | 24.687 | stop |
| H02 | feature_row | off | Đạt | Có | 29 | 15.804 | stop |
| H03 | feature_row | off | Đạt | Không | 30 | 15.872 | stop |
| H03 | feature_row | on | Đạt | Không | 193 | 23.529 | stop |
| H04 | feature_row | on | Đạt | Có | 195 | 23.654 | stop |
| H04 | feature_row | off | Đạt | Có | 32 | 15.853 | stop |
| H05 | feature_row | off | Lỗi | Không | 29 | 15.524 | stop |
| H05 | feature_row | on | Đạt | Không | 191 | 23.338 | stop |
| H06 | feature_row | on | Đạt | Có | 196 | 23.847 | stop |
| H06 | feature_row | off | Đạt | Có | 33 | 15.609 | stop |
| H07 | short_row_or_open_question | off | Đạt | Không | 17 | 15.296 | stop |
| H07 | short_row_or_open_question | on | Đạt | Có | 192 | 23.628 | stop |
| H08 | short_row_or_open_question | on | Đạt | Không | 195 | 23.201 | stop |
| H08 | short_row_or_open_question | off | Lỗi | Không | 33 | 17.861 | stop |
| H09 | short_row_or_open_question | off | Đạt | Không | 26 | 15.486 | stop |
| H09 | short_row_or_open_question | on | Đạt | Không | 200 | 26.167 | stop |
| H10 | short_row_or_open_question | on | Đạt | Có | 180 | 24.027 | stop |
| H10 | short_row_or_open_question | off | Đạt | Có | 17 | 15.246 | stop |

Xem [kết quả JSON](baseline-results.json) để đối chiếu đầu ra đã qua validator, cài đặt và SHA-256. [Hướng dẫn chạy lại](README.md) · [PE07 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t07) · [PE08 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t08)
