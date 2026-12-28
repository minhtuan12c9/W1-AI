# A01 — Agent loop

Xây vòng quan sát, chọn tool, đánh giá và dừng. [Roadmap gốc module 4](https://aim-training-tan.vercel.app/roadmap/library/roadmap-m4)

## Kiến thức cần nắm

- Vòng model → kiểm tool/đối số → chạy tool đã phép → gắn kết quả → đánh giá → tiếp tục hoặc dừng. Phân biệt tool_use, end_turn, max_tokens, pause_turn, refusal và stop_sequence nếu API hỗ trợ.
- end_turn cần cổng hoàn thành. Output bị cắt không tính là thành công. Refusal dừng và ghi vết. Đạt trần trả kết quả từng phần có trạng thái.

## Tiêu chí checkpoint

Có trần lượt, token, thời gian và xử lý rõ từng stop reason. [Đề và tiêu chí AIM](https://aim-training-tan.vercel.app/roadmap?item=16#item-16)

[Yêu cầu module](../requirements.md) · [Đề bài và phân tích](exercise.md)
