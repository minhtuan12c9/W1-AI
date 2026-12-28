# S04 — Mô tả và điều kiện kích hoạt

**Yêu cầu trên AIM.** Mô tả skill làm gì, khi nào dùng và khi nào không dùng. Nộp link mô tả kèm câu hỏi đã thử và trạng thái kích hoạt của mỗi câu.

**Đã làm.** Phân loại ý định theo ngữ cảnh rồi xác nhận độc lập đoạn thể hiện ý định trích xuất trước khi nạp skill. Bộ đánh giá dùng 26 ca gốc và 10 ca hồi quy. [Metadata của skill](../shared/acceptance-criteria-extraction/SKILL.md) · [Bộ ca có nhãn](../shared/acceptance-criteria-extraction/evals/live_cases.json)

**Minh chứng đã đối chiếu.** Artifact run 4 xác nhận 26/26 ca gốc và 10/10 ca hồi quy. Có 16 ca GO và 20 ca NO-GO, precision/recall 100% trong bộ này. N13 đổi từ kích hoạt nhầm ở run 3 sang NO-GO ở run 4. Bảng dùng cùng mã với bộ câu hỏi. [Kết quả từng câu](../shared/acceptance-criteria-extraction/evidence/run-4-results.md#s04) · [Báo cáo định tuyến gốc](../shared/acceptance-criteria-extraction/evidence/live-review.md)

**Đối chiếu phạm vi.** Run 4 đo quyết định định tuyến theo ngữ cảnh. Host chỉ nạp nội dung skill sau GO. Kết quả 36/36 mô tả bộ đã đánh giá và được giữ nguyên khi tái cấu trúc dữ liệu.
