# S06 — Quy trình và vòng phản hồi

**Yêu cầu.** Viết quy trình có bước xác thực, phản hồi khi đầu ra lỗi, giới hạn thử lại và điều kiện kết thúc.

**Đã làm.** Sau khi quyết định GO và có đoạn nguồn hợp lệ, skill sinh bản nháp JSON, kiểm tra schema và ngữ nghĩa, sửa dựa trên lỗi rồi kiểm tra lại. Tổng cộng tối đa ba vòng trong pipeline skill. Nếu vẫn lỗi, host trả trạng thái thất bại. [Quy trình](../shared/acceptance-criteria-extraction/SKILL.md) · [Mã host](../shared/acceptance-criteria-extraction/scripts/agent.py)

**Minh chứng.** Trace offline có một ca sửa hợp lệ ở vòng 2/3. Lần chạy LLM có trace H01 và ca H10 kết thúc mà không trả bản nháp khi nguồn thiếu tiêu chí. [Trace offline](../shared/acceptance-criteria-extraction/evidence/activation-and-repair.txt) · [Báo cáo LLM](../shared/acceptance-criteria-extraction/evidence/live-review.md)
