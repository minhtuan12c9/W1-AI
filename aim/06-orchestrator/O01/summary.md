# O01 — Routing & worker orchestration

**Đề bài.** So cách chọn một worker với cách chia động theo log có sẵn.

**Cách làm.** Baseline chọn worker đầu tiên. Bộ điều phối giao từng phần phát hiện được cho worker tương ứng, giữ trần 2. Hai phương án dùng cùng giới hạn tối đa 2 lời gọi trên mỗi tác vụ và không gọi LLM.

**Kết quả.** Baseline khớp đầy đủ 3/4 ca. Điều phối đạt 4/4, cải thiện ở CI-MIXED bằng một lượt worker thêm. Kết quả đo trên fixture nhỏ.

[Code route và dispatch](../review.py) · [Log bốn ca](../trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
