# T02 — Yêu cầu kỹ thuật về kiến trúc MCP

MCP chuẩn hóa việc tích hợp công cụ. Host quản lý model, người dùng, client và chính sách. Client giữ kết nối với server, thương lượng capability khi khởi tạo, khám phá những gì server công bố và gọi qua JSON-RPC 2.0. Server công bố hợp đồng và thực thi nghiệp vụ.

- `stdio` phù hợp với tiến trình local do host khởi chạy. Streamable HTTP phù hợp với server qua mạng hoặc dùng chung giữa nhiều client. Chọn theo môi trường và giải thích lựa chọn.
- Server primitives gồm **tools** để thực hiện thao tác, **resources** để cung cấp dữ liệu theo URI và **prompts** để cung cấp mẫu tương tác tái sử dụng.
- Client primitives trong roadmap gồm **sampling** để server đề nghị client hỗ trợ sinh nội dung, **roots** để thông báo phạm vi làm việc và **elicitation** để hỏi thêm người dùng. Chỉ dùng capability đã thương lượng. Bài yêu cầu hiểu các primitive, tiêu chí hiển thị không đòi triển khai tất cả.

Tài liệu hóa ranh giới host/client/server, input và output, cách khám phá tool, cách chạy lại và điểm kiểm quyền. Xác nhận bằng lời gọi từ client.

[Roadmap gốc](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3) · [Yêu cầu chung](../requirements.md) · [Bài tập](exercise.md)
