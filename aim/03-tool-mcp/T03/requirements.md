# T03 — Yêu cầu kỹ thuật về quyền MCP

Model chỉ đề xuất thao tác. Host định chính sách theo tool, caller, tài nguyên và tác động. Server tự xác thực và kiểm quyền nghiệp vụ trước khi thực thi. Cấp quyền tối thiểu và giới hạn scope theo tool hoặc nhóm thao tác.

- `allow` cho phép thao tác trong phạm vi. `ask` chờ người có thẩm quyền duyệt. `deny` dừng và ghi nhận sự kiện. Duyệt ở host vẫn chịu kiểm quyền tại server.
- Với remote HTTP, roadmap nêu OAuth 2.1, kiểm audience và tránh token passthrough. Chỉ dùng token với dịch vụ mà token được cấp cho. Rà nguy cơ confused deputy khi server có quyền rộng hơn caller và có thể bị lợi dụng để thực thi thay caller.
- Giữ credential ngoài ngữ cảnh model và trace. Audit sự kiện từ chối sau khi lọc dữ liệu nhạy cảm. Lỗi xác thực hoặc quyền dừng luồng, không tự retry. Nếu demo stdio, giải thích các điểm phải bổ sung khi chuyển sang remote HTTP.

[Roadmap gốc](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3) · [Yêu cầu chung](../requirements.md) · [Bài tập](exercise.md)
