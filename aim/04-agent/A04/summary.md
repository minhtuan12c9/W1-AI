# A04 — Agent runtime & tool belt

**Đề bài.** Chọn vòng lặp tối thiểu cho bài CI và phân quyền tool.

**Cách làm.** Dùng Python cho bài local vì có ít tool, trạng thái nhỏ và cần kiểm giới hạn trực tiếp. Một harness có sẵn phù hợp hơn khi cần quản lý phiên và adapter nhiều nhà cung cấp. Plan chỉ đọc log. Execute yêu cầu xác nhận đúng tên thao tác và đối tượng cho test fixture.

**Kết quả.** Trace xác nhận chế độ plan chặn test dù có xác nhận. Execute với đúng xác nhận được phép chạy kiểm tra giả lập. Shell nằm ngoài allowlist.

[Cấu hình runtime](../shared/runtime.json) · [Host](../shared/agent.py) · [Trace quyền](../shared/offline-trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
