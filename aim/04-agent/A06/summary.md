# A06 — Guardrails & human-in-the-loop

**Đề bài.** Chốt quyền ở host trước tác động lên fixture.

**Cách làm.** Mặc định plan đọc log. Phiên execute cần quyết định duyệt từ caller tin cậy, ràng buộc theo cặp tool và đối tượng. Tool chưa đăng ký bị từ chối. Thao tác xóa là dự báo trên fixture, không thực thi xóa file.

**Kết quả.** Hồi quy đo xóa không duyệt, duyệt sai đối tượng, shell bị từ chối và test fixture đúng xác nhận. Không có tác vụ ghi phá hủy trong demo.

[Chính sách](../shared/runtime.json) · [Chốt quyền](../shared/agent.py) · [Log ca bị chặn](../shared/offline-trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
