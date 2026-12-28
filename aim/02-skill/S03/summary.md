# S03 — Kiểm thử chất lượng và an toàn

**Yêu cầu trên AIM.** Đo baseline trước và sau khi dùng skill, có ca nên và không nên kích hoạt, kèm review script và thư viện. Bài nộp dẫn tới bộ ca và bảng trước/sau.

**Đã làm.** So cùng 10 yêu cầu giữa baseline zero-shot và pipeline đầy đủ. Đo kết quả khớp đáp án, schema, căn cứ nguồn và lỗi từng ca. [Bộ đánh giá](../shared/acceptance-criteria-extraction/evals/live_eval.py)

**Minh chứng đã đối chiếu.** Run 3 ghi 3/10 → 8/10 khớp hoàn toàn. Artifact run 4 xác nhận 3/10 → 7/10, schema và căn cứ nguồn 10/10 → 9/10. H08/H09 có đoạn dư và H10 dừng mà không trả bản nháp. Bảng phân biệt kết quả khớp đáp án với việc chỉ đúng schema. [Kết quả từng ca](../shared/acceptance-criteria-extraction/evidence/run-4-results.md#s03) · [Ca GO và NO-GO](../shared/acceptance-criteria-extraction/evidence/run-4-results.md#s04)

**Rà soát local.** Kiểm tra mã host, validator, dữ liệu đầu vào, quyền CI và các phụ thuộc thực tế của môi trường test. Đường gọi Ollama đã được ràng buộc vào loopback trực tiếp. Kết quả rà soát kỹ thuật và phạm vi quét phụ thuộc được ghi trong ma trận quyền. GitHub chưa có lượt review của mentor hoặc đồng đội trên PR #1. [Ma trận quyền](../shared/acceptance-criteria-extraction/PERMISSIONS.md#rà-soát-local) · [PR #1](https://github.com/minhtuan12c9/W1-AI/pull/1)
