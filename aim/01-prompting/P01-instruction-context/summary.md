# P01 — Thiết kế chỉ dẫn và ngữ cảnh

**Yêu cầu.** Thiết kế chỉ dẫn, ngữ cảnh đầu vào và định dạng JSON cho việc trích nguyên văn tiêu chí nghiệm thu từ đặc tả Android.

**Đã làm.** Tách system prompt và mẫu yêu cầu XML. Hợp đồng dùng `source_id`, `status` và `criteria`. Kết quả thiếu tiêu chí rõ dùng `UNKNOWN` với danh sách rỗng. Validator kiểm tra schema, ID và bằng chứng nguyên văn. [System prompt](system_prompt.txt) · [Mẫu yêu cầu](user_template.txt) · [Schema](../shared/schema.json)

**Minh chứng.** Năm mẫu fixture đều vượt qua validator. Chạy `python -X utf8 aim/01-prompting/shared/validator.py` từ thư mục gốc để tái hiện. [Log fixture](../shared/test_results.txt) · [Nội dung bài](../README.md#p01--instruction--context-design)
