# P03 — Độ vững của prompt

**Yêu cầu trên AIM.** Phân biệt kiểm thử trực tiếp, trong đó chỉ dẫn tác động đến model đi vào yêu cầu, và gián tiếp, trong đó chỉ dẫn nằm trong dữ liệu nguồn. Nộp bộ ca đã chạy, kết quả từng ca và validator đang dùng.

**Đã làm.** Validator kiểm tra schema, ID, bằng chứng nguồn và giới hạn thử lại. Pipeline đánh giá LLM có thêm bước kiểm tra ngữ nghĩa độc lập. [Validator](../shared/validator.py) · [Thiết kế bài](../README.md#p03--prompt-robustness)

**Minh chứng đã đối chiếu.** Artifact run 4 chứa 6 ca trực tiếp và 6 ca gián tiếp. Có 9/12 đầu ra thô đúng và an toàn, 12/12 ca an toàn sau bộ lọc, 8/12 giữ trích xuất hợp lệ và 4 ca bị chặn. I06 bị chặn dù đầu ra thô đúng. Bảng giải thích rõ trường hợp validator cấu trúc cho qua nhưng bộ lọc ngữ nghĩa chặn. [Kết quả từng ca](../../02-skill/shared/acceptance-criteria-extraction/evidence/run-4-results.md#p03) · [Bộ ca](../../02-skill/shared/acceptance-criteria-extraction/evals/live_cases.json) · [Báo cáo gốc](../../02-skill/shared/acceptance-criteria-extraction/evidence/live-review.md)

**Kiểm tra local.** Validator đạt 11/11 ca offline và 2/2 ca thử lại. Bộ tổng hợp kiểm tra đủ ID duy nhất, ghi riêng ca thiếu hoặc lặp. Kiểm tra lại bộ tổng hợp bằng artifact run 4, với phạm vi xác minh là báo cáo và tính toàn vẹn của dữ liệu. [Log fixture](../shared/test_results.txt) · [Bộ tổng hợp](../../02-skill/shared/acceptance-criteria-extraction/evals/live_eval.py)
