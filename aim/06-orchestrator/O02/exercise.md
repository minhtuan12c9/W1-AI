# O02 — Đề bài và phân tích

**Đề bài.** Dừng hoặc khôi phục khi tool lỗi hay hao ngân sách. [Checkpoint trên AIM](https://aim-training-tan.vercel.app/roadmap?item=28#item-28)

**Cần nộp.** Link code retry/ngân sách và log khi tool lỗi.

## Phương án local đề xuất

Giả lập một worker timeout và một lỗi quyền; xác minh chỉ nhánh lỗi tạm thời được retry và kết quả từng phần có trạng thái.

**Điểm tự kiểm.** Tách lỗi tạm thời/vĩnh viễn, giới hạn retry có backoff, không lặp tác dụng phụ, trả best-so-far khi hết ngân sách.

Bài chưa triển khai. Khi hoàn thành, ghi cách làm và minh chứng thật vào `summary.md`. [Yêu cầu kỹ thuật](requirements.md)
