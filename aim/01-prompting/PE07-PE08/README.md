# PE07–PE08 — Độ sâu suy luận và trace kiểm toán

Mục 9 trong DoD Prompting yêu cầu so sánh mức suy luận trên cùng tập đánh giá, chọn mức theo từng tuyến và chỉ tạo trace có thẻ khi cần kiểm toán. Bài này dùng hệ thống trích tiêu chí nghiệm thu của dự án Android làm ví dụ.

- [Báo cáo minh chứng](evidence.md) · [Kết quả theo ca](results.json) · [Kết quả lượt gốc](baseline-evidence.md)
- [PE07 — Trace dành cho kiểm toán](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t07)
- [PE08 — So sánh mức suy luận](https://aim-training-tan.vercel.app/roadmap/library/prompt-engineering-t08)
- [Bộ đánh giá P02](../P02-few-shot/holdout_inputs.jsonl) · [Đáp án dùng để chấm](../P02-few-shot/holdout_gold.jsonl) · [Validator dùng chung](../shared/validator.py)

## Thiết kế

Chia tuyến từ input trước khi đọc đáp án. Dòng yêu cầu có ba cột thuộc `feature_row`. Dòng rút gọn hoặc câu hỏi còn mở thuộc `short_row_or_open_question`. Mỗi ca dùng cùng model, prompt và ràng buộc với hai cấu hình `enable_thinking=false` và `true`. Phép thử dùng Qwen3 trên llama.cpp, nên hai cấu hình này mang nghĩa tắt và bật thinking của Qwen3.

Lượt gốc dùng template và ví dụ hiện hành. Lượt hồi quy sau dùng prompt gọn, chỉ đưa cột điều kiện cuối vào model khi nguồn là bảng, và ghim ID đã biết trong schema. Mỗi phép so sánh giữ nguyên prompt và schema giữa hai mức.

Bộ đánh giá ghi kết quả validator, độ khớp đáp án, token và độ trễ theo từng tuyến. Ngưỡng demo đặt trước là 100% qua validator và ít nhất 75% khớp đáp án. Chọn mức tắt nếu đạt, rồi mới xét mức bật. Nếu cả hai chưa đạt thì trả cho người duyệt. Các ngưỡng này dùng cho benchmark cục bộ, với 10 ca đã dùng trong quá trình phát triển.

Trace tùy chọn xuất tóm tắt kiểm chứng do host lập, gồm mã ca, route, chế độ và kết quả validator. Luồng bình thường chỉ trả JSON hợp lệ. Trace kiểm toán dùng thẻ `<thinking>` cho tóm tắt và `<answer>` cho JSON. Phần reasoning nội bộ từ model được bỏ qua.

## Chạy lại trên Windows

Cần Python, phụ thuộc trong `aim/01-prompting/shared/requirements.txt`, [llama.cpp bản CPU](https://github.com/ggml-org/llama.cpp/releases/tag/b13792) và [Qwen3-0.6B-Q8_0](https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/tree/23749fefcc72300e3a2ad315e1317431b06b590a). Đường dẫn bên dưới giả định đã giải nén runtime và đặt file GGUF vào thư mục hiện hành. Chạy server loopback ở một cửa sổ PowerShell.

```powershell
.\llama-server.exe -m .\Qwen3-0.6B-Q8_0.gguf --alias qwen3-0.6b-pe --host 127.0.0.1 --port 18147 -c 4096 -np 1 -t 6 -ngl 0 --jinja --reasoning-format deepseek --reasoning-budget 160
```

Từ thư mục gốc repo, truyền đường dẫn tuyệt đối đến cùng tệp GGUF. Báo cáo chỉ chứa fixture dự án đã dùng cho bài AIM, kết quả JSON đã xác thực và số đo.

```powershell
python -m pip install -r aim/01-prompting/shared/requirements.txt
python -X utf8 aim/01-prompting/PE07-PE08/evaluate.py --server-version b13792 --model-file 'C:\path\Qwen3-0.6B-Q8_0.gguf' --prompt-profile compact --output "$env:TEMP\aim-pe-compact"
python -X utf8 aim/01-prompting/PE07-PE08/evaluate.py --server-version b13792 --model-file 'C:\path\Qwen3-0.6B-Q8_0.gguf' --prompt-profile original --output "$env:TEMP\aim-pe-baseline"
```

Hai lệnh ghi báo cáo của lượt chạy mới vào các thư mục tạm khác nhau. Báo cáo minh chứng trong repo có phần đối chiếu giữa hai lượt đã ghi nhận.
