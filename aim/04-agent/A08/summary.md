# A08 — Observability & failure modes

**Đề bài.** Ghi đủ dữ liệu để truy vết nguyên nhân agent dừng.

**Cách làm.** Mỗi run có ID, model, phiên bản prompt và stop reason. Mỗi lượt ghi token vào/ra, thời gian model, tool và độ trễ tool. Trace chỉ ghi tên tool trong allowlist và mã đối số đã duyệt.

**Kết quả.** `repeated_action` từ model được giữ làm ca hồi quy cùng `premature_end`, `invalid_argument`, `permission_denied`, `approval_required`, lý do dừng nhà cung cấp và các ca chạm trần. Bộ hồi quy đạt 14/14.

[Trace model](../shared/live-trace.json) · [Lỗi lặp quan sát được](../shared/live-baseline-trace.json) · [Bộ hồi quy](../shared/eval_cases.json) · [Kết quả hồi quy](../shared/offline-trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
