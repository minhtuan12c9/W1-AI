# P02 — Ví dụ few-shot

**Yêu cầu.** So sánh hiệu quả của few-shot với phiên bản không có ví dụ bằng cùng bộ câu hỏi và thước đo.

**Đã làm.** Chạy zero-shot và four-shot với cùng system prompt, model, tham số và schema trên 10 ca cố định. Đáp án tham chiếu chỉ dùng để chấm. [Bốn ví dụ](fewshot_examples.txt) · [Đầu vào](holdout_inputs.jsonl) · [Đáp án](holdout_gold.jsonl)

**Minh chứng.** GitHub Actions run 4 ghi 3/10 → 10/10 khớp hoàn toàn. Schema và đối chiếu nguồn đạt 10/10 ở cả hai cấu hình. Đây là kết quả hồi quy trên bộ đã xem trong quá trình chỉnh prompt. Cần bộ mới để đo khả năng khái quát. [Báo cáo thực thi](../../02-skill/shared/acceptance-criteria-extraction/evidence/live-review.md)
