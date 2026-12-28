# T01 — Yêu cầu kỹ thuật về tool schema

Tool calling dùng khi model cần tra cứu hoặc đề xuất thao tác bên ngoài. Định nghĩa tool với tên, mô tả khi dùng, input có kiểu và ràng buộc, kết quả và lỗi. Host kiểm tra tên và tham số trước khi thực thi. Dùng strict schema nếu nền tảng hỗ trợ và giữ validation ở host.

Roadmap mô tả vòng `tool_use` → `tool_result`: model đề xuất tên và đối số, host thực thi rồi trả kết quả gắn với lời gọi. `stop_reason: tool_use` báo cần xử lý lời gọi. Hiểu bốn lựa chọn `tool_choice` gồm tự chọn, bắt buộc một tool, chọn tool cụ thể và không dùng tool. Tên trường tùy provider. Các lời gọi độc lập có thể chạy song song, với kết quả được ghép về đúng ID.

Trả kết quả ngắn gọn đủ cho model tiếp tục. Lỗi validation trả `is_error` và lý do có thể sửa. Tên lạ hoặc input sai phải bị chặn trước khi gọi nghiệp vụ. Áp dụng giới hạn retry chung.

[Roadmap gốc](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m3) · [Yêu cầu chung](../requirements.md) · [Bài tập](exercise.md)
