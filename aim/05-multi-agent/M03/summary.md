# M03 — Result reconciliation

**Đề bài.** Chọn giữa hai đề xuất mâu thuẫn cho báo cáo trạng thái issue.

**Cách làm.** Hai đề xuất giả lập lần lượt bỏ field và điền `UNKNOWN` khi thiếu bằng chứng. Người tích hợp là maintainer. Hợp đồng đã chọn trước yêu cầu luôn có trường `status`. Test chung so JSON của ca có và thiếu dữ liệu.

**Kết quả.** Bỏ trường đạt 1/2. Điền `UNKNOWN` đạt 2/2 và kiểm lại sau khi chọn. Đây là test hợp đồng độc lập với dữ liệu CI của M01.

[Hai kết quả và quyết định](trace.json) · [Đề xuất và test](reconcile.py)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
