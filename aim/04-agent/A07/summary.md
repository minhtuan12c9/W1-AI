# A07 — Subagents

**Đề bài.** Giao hai việc độc lập là đọc log unit và đọc log build của CI-MIXED.

**Cách làm.** Mỗi phiên chỉ nhận một dòng log và hợp đồng riêng. Không cấp tool cho model. Host kiểm nhãn trả về rồi gắn dòng nguồn. Một lượt gọi mỗi worker, không giao việc lồng nhau.

**Kết quả.** Hai tiến trình model local độc lập trả `duplicate_transaction` và `missing_namespace` với bằng chứng từ nguồn của mình.

[Brief](../../05-multi-agent/M02/briefs.json) · [Worker](../shared/worker.py) · [Phiên unit](../../05-multi-agent/M01/unit-session.json) · [Phiên build](../../05-multi-agent/M01/build-session.json) · [Log giao việc](../../05-multi-agent/M01/integration.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
