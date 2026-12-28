# Skill trích xuất tiêu chí nghiệm thu — v1.1.0

Skill hỗ trợ phát triển AI Personal Finance Assistant trên Android (VND, xử lý trên thiết bị). Đầu vào là đoạn đặc tả đã được cung cấp, đầu ra là bản nháp tiêu chí nghiệm thu có căn cứ. Dữ liệu đánh giá chỉ gồm yêu cầu tối thiểu và dữ liệu giả lập.

## Luồng thực thi

- Host gửi metadata và yêu cầu của người dùng vào bước phân loại ý định. Mọi đề xuất GO phải có một lần xác nhận độc lập theo ngữ cảnh và trích được đoạn thể hiện ý định trích xuất. Sau khi xác nhận GO, host mới nạp chỉ dẫn, hợp đồng và mẫu. Nếu thiếu đoạn nguồn, skill yêu cầu bổ sung. [Chỉ dẫn runtime](SKILL.md)
- Host gọi Ollama trên máy với cùng model và tham số. Validator của Module 1 kiểm tra schema, ID và trích dẫn nguồn. Một ngữ cảnh LLM riêng đánh giá tính trung thực của bản nháp. Tối đa ba vòng xác thực. [Mã host](scripts/agent.py) · [Hợp đồng](references/contract.md) · [Ma trận quyền](PERMISSIONS.md)
- Nguyên mẫu offline v1.0 được lưu làm minh chứng S05. Log của nguyên mẫu mô tả phép thử xác định trước. [Script nguyên mẫu](scripts/extract.py) · [Log offline](evidence/evaluation.txt) · [Trace nạp và sửa](evidence/activation-and-repair.txt)

## Đánh giá

- P02 so sánh zero-shot và four-shot trên cùng 10 đầu vào cố định. Đáp án chỉ dùng để chấm. Kết quả sau chỉnh prompt là số đo hồi quy. [Tóm tắt P02](../../../01-prompting/P02-few-shot/summary.md)
- S03 dùng lại 10 đầu vào trên để so sánh baseline zero-shot và pipeline có skill. Báo điểm khớp đáp án, schema, căn cứ nguồn và lỗi từng ca.
- S04 dùng 26 ca kích hoạt có nhãn và 10 ca hồi quy, trong đó có diễn đạt lại và yêu cầu gần giống. Nhãn kỳ vọng chỉ dùng khi chấm. [Ca đánh giá](evals/live_cases.json)
- P03 và S07 ghi số ca an toàn và khả năng giữ lại kết quả hợp lệ trên tập 12 ca đã định nghĩa. Báo cáo lưu đầu ra và các trường hợp bị chặn. [Báo cáo thực thi](evidence/live-review.md)

Workflow dùng model Qwen3:4B trên Ollama, lưu cấu hình, checksum tập dữ liệu và artifact theo lần chạy. PR vẫn cần review độc lập đối với script, quyền và tiêu chí phát hành. [Workflow](../../../../.github/workflows/aim-live-eval.yml) · [Vòng đời](LIFECYCLE.md)

## Chạy trên máy

Cài Python và Ollama, tải `qwen3:4b` và chạy Ollama tại `127.0.0.1:11434`. Chạy lệnh từ thư mục gốc repo. Chỉ dùng dữ liệu giả lập.

```powershell
python -m pip install -r aim/01-prompting/shared/requirements.txt
$skillPath = 'aim/02-skill/shared/acceptance-criteria-extraction'
python -X utf8 "$skillPath/scripts/agent.py" demo
python -X utf8 "$skillPath/evals/live_eval.py" prompt
python -X utf8 "$skillPath/evals/live_eval.py" trigger
```

Workflow ghi quy trình đánh giá phòng vệ bằng Promptfoo. Artifact sinh khi chạy được lưu vào `live-evidence/` ở gốc repo. Giữ nguyên nội dung `SKILL.md` và `references/contract.md` khi đối chiếu với các phép đo cũ vì host đưa hai tệp này vào ngữ cảnh model. Tên đường dẫn `prompting/validator.py` trong hợp đồng là nhãn lịch sử. Host hiện nạp validator từ `aim/01-prompting/shared/`.
