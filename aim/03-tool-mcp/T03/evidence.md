# T03 — Quyền MCP và log từ chối

[Cấu hình quyền](../shared/policy.json) · [Kiểm quyền ở host](../shared/client.py) · [Kiểm quyền ở server](../shared/server.py) · [Log thực thi](trace.json)

## Quyền tối thiểu

Server chỉ công bố `search_issues` và chỉ cấp scope `issues:read` cho connector cố định. Host chọn hành động theo allowlist trước khi gửi. Server tự kiểm scope và schema kể cả khi SDK client gọi thẳng server mà không đi qua host.

| Hành động | Host | Server |
|---|---|---|
| Tìm issue đang hoạt động | **allow** | Kiểm scope đọc và schema rồi tra fixture |
| Tìm cả issue đã hoàn tất | **ask** | Phần phê duyệt thuộc host. Server vẫn kiểm scope đọc và schema. |
| Xóa issue, kể cả có xác nhận ở host | **deny** | Trả `PERMISSION_DENIED` và không thực hiện ghi |
| Tên tool lạ | **deny** | Trả `PERMISSION_DENIED` |

Demo nhận xác nhận qua tham số riêng của hàm host, do test mô phỏng. Trường `approved` mà model chèn vào đối số bị từ chối theo schema. Server stdio chạy với quyền kết nối cố định và cùng danh tính tiến trình local. Quy tắc `ask` trước khi đọc issue đã hoàn tất là bước duyệt ở host trong phạm vi đọc đã cấp. Nếu dữ liệu này cần quyền riêng, server phải kiểm quyền đọc riêng hoặc nhận bằng chứng phê duyệt ràng buộc với yêu cầu.

## Log lần gọi bị từ chối

| Ca chạy | Kết quả | Lời gọi MCP | Retry |
|---|---|---:|---:|
| Host nhận yêu cầu `delete_issue` cho AIM-102, kể cả với xác nhận | `PERMISSION_DENIED` | 0 | 0 |
| SDK client kiểm riêng ranh giới server với cùng yêu cầu | `isError=true`, `PERMISSION_DENIED` | 1 | 0 |

Trong trace, trường `is_error` là tên chuẩn hóa của host cho `isError` từ MCP. SHA-256 fixture trước và sau trùng nhau. Các ca đọc hợp lệ, đợi duyệt, đọc sau khi xác nhận, chèn trường thừa và tên lạ đều được chạy cùng lượt. [Log từng quyết định](trace.json) · [Lệnh kiểm thử](../shared/verify.py)

## Rà credential và ranh giới tin cậy

- Test sinh marker ngẫu nhiên giả lập credential, đặt ở môi trường test và đưa marker vào trường đối số bị cấm và tên tool không được phép. Kiểm marker vắng mặt trong trace chuẩn hóa và stderr của server. Trace chỉ ghi quyết định, số lần gửi và kết quả đã kiểm. Test không dùng credential thật.
- Chặn ở host hạn chế yêu cầu không cần thiết. Kiểm quyền tại server giữ ranh giới khi client khác gọi connector. Nếu server có quyền rộng hơn caller, server có thể trở thành **confused deputy** và thực thi thay caller. Chỉ cấp đọc ở connector này, đồng thời giữ đường ghi ngoài hợp đồng đã công bố.
- Khi chuyển sang **Streamable HTTP** có truy cập hạn chế, dùng OAuth 2.1 theo đặc tả áp dụng, kiểm token theo issuer, thời hạn, audience/resource và scope trước khi chạy. Không chuyển nguyên token nhận từ MCP client cho downstream. Ràng buộc danh tính và hành động, kiểm quyền tại dịch vụ nhận và chỉ log trường đã lọc. Demo stdio không có luồng OAuth hay connector mạng. [Authorization](https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization) · [MCP Security Best Practices](https://modelcontextprotocol.io/specification/2025-11-25/basic/security_best_practices)

## Chạy lại

Cài môi trường theo [T02](../T02/evidence.md#chạy-lại), rồi chạy từ gốc repo.

```powershell
.\.venv-mcp\Scripts\python.exe -X utf8 aim/03-tool-mcp/shared/verify.py T03
```
