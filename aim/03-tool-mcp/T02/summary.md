# T02 — Tóm tắt ôn tập

- **Đề bài.** Dựng MCP server tìm issue và chứng minh một client gọi được nó.
- **Cách làm.** Host áp chính sách, MCP client thương lượng capabilities và gửi JSON-RPC qua stdio, server kiểm schema rồi đọc fixture T01. Tool tìm issue, resource cung cấp hướng dẫn theo URI, prompt cung cấp mẫu tóm tắt.
- **Kết quả.** Client local đọc được cả ba primitive và tìm `AIM-102` với trạng thái `OPEN`. Test mã không tồn tại và input sai cũng qua. [Ảnh, trace và lệnh chạy](evidence.md)
- **Điểm cần nhớ.** stdio hợp với tiến trình local do host khởi chạy. Streamable HTTP hợp với server dùng qua mạng và cần ranh giới xác thực phù hợp.
