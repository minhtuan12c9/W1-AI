# T02 — MCP architecture và demo client

[Mã server](../shared/server.py) · [Mã client và host](../shared/client.py) · [Cấu hình client mẫu](client-config.example.json) · [Trace chạy local](trace.json)

## Vai trò và luồng gọi

**Host** quản lý phiên và quyết định yêu cầu nào được gửi. Trong demo, `verify.py` cung cấp yêu cầu mẫu và dùng `host_call` để kiểm chính sách. **Client** là `ClientSession` của Python MCP SDK. Nó giữ kết nối với một server, khởi tạo phiên, nhận capabilities, khám phá và gửi yêu cầu JSON-RPC 2.0. **Server** chạy trong tiến trình riêng, công bố primitive, kiểm schema và phạm vi đọc, rồi trả dữ liệu issue giả lập.

```mermaid
sequenceDiagram
    participant H as Host demo
    participant C as MCP ClientSession
    participant S as MCP issue server
    H->>C: Khởi chạy server và mở phiên
    C->>S: initialize qua stdio
    S-->>C: Phiên bản giao thức và capabilities
    C->>S: notifications/initialized
    C->>S: tools/list, resources/list, prompts/list
    H->>C: Cho phép search_issues
    C->>S: tools/call search_issues
    S-->>C: AIM-102 OPEN
    C-->>H: Kết quả có cấu trúc
```

| Primitive | Mục đích | Kiểm thử trong demo |
|---|---|---|
| Tools | Thực hiện một thao tác với tham số có schema | Khám phá và gọi `search_issues` |
| Resources | Cung cấp dữ liệu/ngữ cảnh đọc theo URI | Đọc `aim://issues/guide` |
| Prompts | Lấy mẫu tương tác để host dùng lại khi cần | Lấy `summarize_issue_search` |

Phía client, **roots** cho server biết phạm vi làm việc, **sampling** cho phép server đề nghị client sinh nội dung, **elicitation** cho phép server hỏi thêm người dùng. Demo này không yêu cầu ba capability đó. Chính sách quyền quyết định truy cập độc lập với capability đã thương lượng.

## Chọn transport

- **stdio** phù hợp demo local này. Client khởi chạy và kết thúc server, truyền JSON-RPC bằng stdin/stdout. Log chẩn đoán dùng stderr. Không cần mở cổng hay triển khai HTTP.
- **Streamable HTTP** phù hợp khi server chạy riêng qua mạng hoặc phục vụ nhiều client. Dùng endpoint MCP qua HTTP, có thể trả JSON hoặc stream SSE tùy trao đổi và phiên bản giao thức. Cần bảo vệ endpoint, xác thực caller nếu dữ liệu hạn chế và thực thi quyền tại server. Demo kiểm thử stdio.

Tham chiếu theo phiên bản giao thức demo sử dụng. [Kiến trúc MCP](https://modelcontextprotocol.io/specification/2025-11-25/architecture) · [Lifecycle](https://modelcontextprotocol.io/specification/2025-11-25/basic/lifecycle) · [Transports](https://modelcontextprotocol.io/specification/2025-11-25/basic/transports) · [Roadmap AIM](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3)

## Kết quả client thật

![Kết quả client MCP khởi tạo và gọi search_issues](client-result.png)

Ảnh được trình bày từ [trace của lượt chạy thật](trace.json) và cho thấy client khám phá ba nhóm primitive, gửi `query=aim-102` và nhận `AIM-102 OPEN`. Tập kiểm thử còn xác nhận tìm mã không có trả danh sách rỗng và đối số dạng số bị server từ chối. Cấu hình mẫu dựa trên client có mục `mcpServers` và cần thay hai đường dẫn tuyệt đối theo máy sử dụng.

## Chạy lại

Từ gốc repo, dùng Python 3.11 và môi trường ảo.

```powershell
python -m venv .venv-mcp
.\.venv-mcp\Scripts\python.exe -m pip install -r aim/03-tool-mcp/shared/requirements.txt
.\.venv-mcp\Scripts\python.exe -X utf8 aim/03-tool-mcp/shared/verify.py T02
```

SDK tự khởi chạy server, kết thúc tiến trình khi đóng phiên và in trace sau khi toàn bộ kiểm tra đã qua.
