# AI Personal Finance Assistant

Dự án trợ lý quản lý chi tiêu cá nhân trên Android cho người dùng tại Việt Nam. Luồng chính ghi nhận thông báo giao dịch từ nguồn đã được người dùng cho phép, tạo mục chờ phân loại và gợi ý danh mục để người dùng xác nhận.

## Cấu trúc dự án

| Thư mục | Nội dung |
|---|---|
| [aim/00-prepare](aim/00-prepare/summary.md) | Sổ tay kỹ thuật AIM |
| [aim/01-prompting](aim/01-prompting/README.md) | P01, P02, P03 và tài nguyên kiểm thử dùng chung |
| [aim/02-skill](aim/02-skill/README.md) | S01, S03–S07 và skill trích xuất tiêu chí nghiệm thu |
| [source/FE](source/FE/README.md) | Vị trí dành cho giao diện Android |
| [source/BE](source/BE/README.md) | Vị trí dành cho nghiệp vụ và dữ liệu Android |
| [docs](docs/AI_Finance_Assistant_Project_Spec.md) | Đặc tả gốc của sản phẩm |

Mở [agent.md](agent.md) để xem phạm vi sản phẩm và quy trình review trên máy. Các bài AIM có `summary.md` dẫn tới phần đã làm, minh chứng và giới hạn của kiểm thử. Hai thư mục `source` hiện có tài liệu định phạm vi. Mã Android và bản APK thuộc giai đoạn triển khai tiếp theo.

Với bài AIM, bắt đầu từ [workflow.md](workflow.md) để xem tiến độ, yêu cầu theo module và quy trình viết tóm tắt sau mỗi checkpoint.

## Chạy kiểm thử validator trên Windows

Từ thư mục gốc, dùng Python 3 và chạy các lệnh sau trong PowerShell.

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r aim/01-prompting/shared/requirements.txt
.\.venv\Scripts\python.exe -X utf8 aim/01-prompting/shared/validator.py
```

Xem hướng dẫn và kết quả các lần chạy LLM trong [tài liệu của skill](aim/02-skill/shared/acceptance-criteria-extraction/README.md) và [báo cáo thực thi](aim/02-skill/shared/acceptance-criteria-extraction/evidence/live-review.md).
