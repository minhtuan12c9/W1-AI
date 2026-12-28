# S01 — Cấu trúc skill

**Yêu cầu.** Đóng gói skill có metadata, chỉ dẫn, tài liệu tham chiếu, mẫu và script. Minh chứng thứ tự nạp tài nguyên.

**Đã làm.** Host đọc metadata để quyết định bước tiếp theo. Khi xác nhận GO, host nạp nội dung skill, sau đó mới đọc hợp đồng và mẫu đầu ra. Gom tài nguyên trong một thư mục trùng tên metadata. [File skill](../shared/acceptance-criteria-extraction/SKILL.md) · [Mẫu JSON](../shared/acceptance-criteria-extraction/assets/output.json)

**Minh chứng.** Trace nguyên mẫu ghi đủ ba tầng nạp, còn báo cáo LLM có trace H01 của pipeline về sau. [Trace offline](../shared/acceptance-criteria-extraction/evidence/activation-and-repair.txt) · [Báo cáo LLM](../shared/acceptance-criteria-extraction/evidence/live-review.md)
