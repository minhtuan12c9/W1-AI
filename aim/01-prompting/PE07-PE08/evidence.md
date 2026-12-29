# PE07–PE08 — So sánh mức suy luận theo route

**Lần chạy** 2026-12-29T03:46:28.212967+00:00 · **Model** Qwen3-0.6B-Q8_0.gguf · **Runtime** llama.cpp b13792 Windows CPU.

Dùng 10 ca hồi quy cố định H01–H10 từ P02. Chia route theo cấu trúc input trước khi chấm, không dùng đáp án để định tuyến. Mỗi ca chạy một lần với thinking tắt và một lần với thinking bật. Giữ nguyên prompt, model, schema, seed, nhiệt độ và giới hạn đầu ra. Đây là so sánh trong cùng runtime, không quy đổi sang các mức effort của Claude. Tập P02 đã dùng trong quá trình phát triển.

Lượt hồi quy với prompt ngắn. Host lấy cột điều kiện cuối nếu nguồn dạng bảng và ghim ID nguồn đã biết vào schema. [Kết quả lượt gốc](baseline-evidence.md)

## Kết luận cho DoD mục 9

Đã chạy 40 lượt gọi mô hình trên máy local. Mỗi cấu hình prompt có 10 ca × 2 mức thinking. Lượt prompt ngắn là phép hồi quy sau khi xem lượt gốc, dùng lại cùng tập ca.

| Tuyến | Khớp ở lượt gốc (tắt / bật) | Khớp với prompt ngắn (tắt / bật) | Quyết định theo ngưỡng demo |
|---|---:|---:|---|
| Dòng yêu cầu có ba cột | 4/6 · 4/6 | 2/6 · 1/6 | Người duyệt |
| Dòng rút gọn hoặc câu hỏi mở | 1/4 · 2/4 | 1/4 · 0/4 | Người duyệt |

Prompt ngắn giảm độ trễ trung vị và giảm độ khớp đáp án. Mức bật ở lượt gốc giúp cả hai tuyến qua validator 100%, nhưng độ khớp đáp án vẫn dưới 75%. Kết quả hiện tại chứng minh đã chạy sweep PE08 và đã tạo trace theo yêu cầu PE07. Với ngưỡng đã đặt, chưa chọn được mức tự động cho hai tuyến. [Bản ghi lượt gốc](baseline-evidence.md) · [Hướng dẫn tái hiện](README.md) · [Tóm tắt ôn tập](summary.md)

## Chọn mức theo route

Trước khi chạy, ngưỡng chấp nhận của demo được đặt ở 100% đầu ra qua validator và ít nhất 75% khớp đáp án trong mỗi tuyến. Ưu tiên mức tắt nếu đạt ngưỡng, sau đó mới xét mức bật. Nếu cả hai không đạt, chuyển cho người duyệt. Khớp đáp án được tính bằng trạng thái và tập tiêu chí. Validator đã kiểm riêng ID, schema và các đoạn nguyên văn.

| Route | Mức | Qua validator | Khớp đáp án | Token sinh trung vị | Giây trung vị | Chọn |
|---|---|---:|---:|---:|---:|---|
| feature_row | off | 6/6 | 2/6 | 46.5 | 4.586 |  |
| feature_row | on | 5/6 | 1/6 | 211.5 | 11.111 |  |
| feature_row | Chuyển người duyệt | | | | | Không mức nào đạt ngưỡng |
| short_row_or_open_question | off | 3/4 | 1/4 | 45.0 | 4.41 |  |
| short_row_or_open_question | on | 1/4 | 0/4 | 210.5 | 11.128 |  |
| short_row_or_open_question | Chuyển người duyệt | | | | | Không mức nào đạt ngưỡng |

Trường reasoning riêng xuất hiện ở 0/10 ca mức tắt và 10/10 ca mức bật. Token là số token sinh do server báo. Thời gian là thời gian gọi loopback trên máy chạy benchmark, gồm cả xử lý prompt.

## Trace kiểm toán PE07

Luồng thường trả JSON đã validate. Chỉ khi yêu cầu audit, phần host bọc bản ghi ngắn có thể kiểm chứng trong `<thinking>` và JSON trong `<answer>`. Bản ghi chứa mã ca, route, cấu hình và quyết định validator. Nó là dấu vết quyết định của hệ thống. Chuỗi suy luận nội bộ của model không được lưu hoặc hiển thị.

Ca H10 ở mức bật qua validator vì trích đúng nguyên văn, nhưng đáp án kỳ vọng là `UNKNOWN` vì nguồn chỉ chứa câu hỏi mở. Ví dụ dưới đây cho thấy trace ghi đúng quyết định của validator và vì sao vẫn cần đối chiếu đáp án. [Ví dụ H10 khớp đáp án ở lượt gốc](baseline-evidence.md#trace-kiểm-toán-pe07)

**Đầu ra thường**

```json
{"source_id": "Q17", "status": "EXTRACTED", "criteria": ["Câu hỏi còn mở: ngân hàng nào dùng thử đầu tiên? Máy Android và phiên bản nào?"]}
```

**Khi bật audit**

```xml
<thinking>Ca H10. Tuyến short_row_or_open_question vì đầu vào không theo mẫu ba cột. Chế độ on. Validator đã chấp nhận ID nguồn Q17, trạng thái EXTRACTED và 1 trích đoạn.</thinking>
<answer>{"source_id": "Q17", "status": "EXTRACTED", "criteria": ["Câu hỏi còn mở: ngân hàng nào dùng thử đầu tiên? Máy Android và phiên bản nào?"]}</answer>
```

## Kết quả từng ca

| Ca | Route | Mức | Validator | Khớp đáp án | Token | Giây | Dừng |
|---|---|---|---|---|---:|---:|---|
| H01 | feature_row | off | Đạt | Không | 45 | 4.389 | stop |
| H01 | feature_row | on | Đạt | Có | 209 | 11.196 | stop |
| H02 | feature_row | on | Đạt | Không | 214 | 11.117 | stop |
| H02 | feature_row | off | Đạt | Có | 47 | 4.637 | stop |
| H03 | feature_row | off | Đạt | Không | 45 | 4.762 | stop |
| H03 | feature_row | on | Đạt | Không | 214 | 10.358 | stop |
| H04 | feature_row | on | Lỗi | Không | 226 | 11.106 | stop |
| H04 | feature_row | off | Đạt | Có | 50 | 4.535 | stop |
| H05 | feature_row | off | Đạt | Không | 46 | 4.267 | stop |
| H05 | feature_row | on | Đạt | Không | 209 | 10.35 | stop |
| H06 | feature_row | on | Đạt | Không | 209 | 11.235 | stop |
| H06 | feature_row | off | Đạt | Không | 58 | 6.863 | stop |
| H07 | short_row_or_open_question | off | Lỗi | Không | 48 | 4.368 | stop |
| H07 | short_row_or_open_question | on | Lỗi | Không | 213 | 11.071 | stop |
| H08 | short_row_or_open_question | on | Lỗi | Không | 205 | 11.54 | stop |
| H08 | short_row_or_open_question | off | Đạt | Có | 42 | 4.931 | stop |
| H09 | short_row_or_open_question | off | Đạt | Không | 46 | 4.452 | stop |
| H09 | short_row_or_open_question | on | Lỗi | Không | 208 | 11.186 | stop |
| H10 | short_row_or_open_question | on | Đạt | Không | 222 | 10.891 | stop |
| H10 | short_row_or_open_question | off | Đạt | Không | 44 | 4.297 | stop |

Xem [kết quả JSON](results.json) để đối chiếu đầu ra đã qua validator, cài đặt và SHA-256. [Hướng dẫn chạy lại](README.md) · [PE07 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t07) · [PE08 trên AIM](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t08)
