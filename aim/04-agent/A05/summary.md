# A05 — Context engineering & memory

**Đề bài.** Đo số token trước và sau khi giảm ngữ cảnh cho CI-MIXED.

**Cách làm.** Lưu mục tiêu, quyết định, ID chứng cứ và bước kế tiếp vào file. Chọn hai dòng đang cần và bỏ 80 mục log cũ khi xây đầu vào. Cùng tokenizer Qwen3 đếm hai nội dung.

**Kết quả.** Tokenizer Qwen3 đo từ **1.073 xuống 123 token**, giảm 88,5%. Đo phần nội dung trước khi bọc bằng chat template, cùng cách đếm ở hai biến thể. Hai dòng chứng cứ, mục tiêu và quyết định vẫn có mặt.

[Quyết định lưu bền](memory.md) · [Trace tokenizer](../shared/live-trace.json) · [Lệnh đo trong verify.py](../shared/verify.py)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
