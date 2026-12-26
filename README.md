# W1-AI — AIM Training

Bài thực hành tuần 1 cho dự án AI Personal Finance Assistant (Android).

## Prompting

- [P01 — Instruction & context design](prompting/README.md#p01--instruction--context-design)
- [P02 — Few-shot examples](prompting/README.md#p02--few-shot-examples)
- [P03 — Prompt robustness](prompting/README.md#p03--prompt-robustness)
- [Mã validator và bộ fixture](prompting/)
- [Log kiểm thử offline](prompting/test_results.txt)

Tái hiện kiểm thử: vào thư mục `prompting`, cài `requirements.txt`, chạy `python validator.py`.

**Trạng thái:** đây là bộ minh chứng thiết kế prompt và kiểm thử validator, không phải mã nguồn Android đã chạy; đánh giá LLM độc lập trên holdout và red-team vẫn cần thực hiện. Chỉ có dữ liệu giả lập và các đoạn yêu cầu cần thiết cho bài tập; không chứa toàn bộ đặc tả, dữ liệu ngân hàng thật hay thông tin đăng nhập.
