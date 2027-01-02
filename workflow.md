# Workflow học AIM và tiếp tục công việc trong chat mới

## Bắt đầu

1. Mở workspace `D:\Project\AI`. Đọc [AGENTS.md](AGENTS.md), [agent.md](agent.md) và mục **Tiến độ** bên dưới. Nếu bài cần ngữ cảnh sản phẩm, mở đúng phần liên quan trong [đặc tả Android](docs/AI_Finance_Assistant_Project_Spec.md).
2. Xác định module và checkpoint từ yêu cầu của chủ dự án. Kiểm tra `git status` và đọc bản `summary.md`/minh chứng hiện có nếu tiếp tục một bài đã làm.
3. Mở [Roadmap gốc](https://aim-training-tan.vercel.app/roadmap/library/roadmap-overview), chọn module tương ứng để đọc kiến thức, checklist và cổng đánh giá. Mở [Lộ trình cá nhân](https://aim-training-tan.vercel.app/roadmap) để đọc đúng đề, mục cần nộp, rubric, trạng thái và nhận xét mentor nếu có. Ghi rõ điểm nào chưa xác minh được. Nếu nguồn hiện tại khác file local, cập nhật tài liệu và ghi rõ thay đổi trước khi thực hiện.

Các module chứa `requirements.md` chung. Mỗi checkpoint có hai file đầu vào. `requirements.md` ghi kiến thức và tiêu chí theo roadmap. `exercise.md` ghi đề, thứ cần nộp và phương án áp dụng cho dự án. Sau khi làm xong, `summary.md` ghi việc đã làm và bằng chứng thật.

## Làm bài và nghiệm thu

1. Đọc cả yêu cầu chung và hai file của checkpoint. Đối chiếu từng tiêu chí với phương án, phép kiểm và minh chứng cần tạo. Ghi riêng lựa chọn của dự án và yêu cầu AIM. Khi ngưỡng do đội đặt chưa có, ghi chờ xác nhận.
2. Làm trong thư mục checkpoint ở local. Dùng `shared/` cho tài nguyên chung thực sự, giữ liên kết đến bằng chứng cũ. Dùng dữ liệu giả lập hoặc đã ẩn danh. Phân biệt sản phẩm Android trong `source/` và bài tập trong `aim/`.
3. Kiểm thử luồng đúng, ca lỗi hoặc từ chối và cổng đánh giá liên quan. Ghi lệnh, cấu hình, số đo, đường dẫn minh chứng và giới hạn. Gọi đúng tên loại minh chứng, chẳng hạn fixture offline, chạy LLM, demo trên client hoặc test Android. Chỉ ghi đã đạt khi có kết quả kiểm chứng.
4. Viết `summary.md` bằng tiếng Việt để ôn trong khoảng một phút. Dùng từ ngữ dễ nói lại khi mentor hỏi. Đặt số liệu và kết luận chính ở đây, dẫn link đến log dài hoặc bảng theo ca. Cập nhật dòng tiến độ và việc tiếp theo nếu chúng thay đổi.
5. Bàn giao để chủ dự án review. Commit, push hoặc nộp bài chỉ khi được yêu cầu tương ứng. Khi chuẩn bị nộp, kiểm tra link dẫn đúng tệp và phiên bản GitHub. Trạng thái chờ chấm và trạng thái hoàn thành cục bộ là hai thông tin cần ghi riêng.

### Mẫu tóm tắt để ôn

```markdown
# <Mã bài> — <Tên bài>

- **Đề bài.** Bài muốn kiểm tra kiến thức gì và cần nộp gì?
- **Cách làm.** Mình làm theo 2–3 bước nào, vì sao chọn cách đó?
- **Kết quả.** Đã chạy cách nào, kết quả chính là gì và xem minh chứng ở đâu?
- **Điểm cần nhớ.** Một điều có thể giải thích cho mentor, kèm giới hạn hoặc phần còn chờ nếu có.
```

## Tiến độ

Bảng dưới đây ghi trạng thái đọc trực tiếp trên AIM khi rà soát tài liệu. Khi tiếp tục trong chat mới, kiểm tra lại AIM nếu công việc phụ thuộc vào kết quả chấm hoặc trạng thái mở rank. Lần cập nhật này chuẩn bị và bổ sung tài liệu local.

| Module | Trạng thái và điểm bắt đầu |
|---|---|
| 00 — Chuẩn bị | Ba mục chuẩn bị đã xong. [Sổ tay và tóm tắt](aim/00-prepare/summary.md) |
| [01 — Prompting](aim/01-prompting/requirements.md) | P01, P02 đã xong trên AIM. P03 chờ chấm. Có validator và minh chứng cũ. |
| [02 — Skill](aim/02-skill/requirements.md) | S01, S05, S06 đã xong trên AIM. S03, S04, S07 chờ chấm. S03/S07 còn phần review độc lập theo minh chứng hiện có. |
| [03 — Tool Calling, MCP](aim/03-tool-mcp/requirements.md) | Rank Tool & MCP đã mở. [T01](aim/03-tool-mcp/T01/summary.md), [T02](aim/03-tool-mcp/T02/summary.md) và [T03](aim/03-tool-mcp/T03/summary.md) có bài làm và minh chứng local. Các bản nháp do chủ dự án review trước khi nộp AIM. |
| [04 — Agent](aim/04-agent/requirements.md) | A01–A08 có bài làm và minh chứng local. [Kết quả và cách chạy lại của rank Agent](aim/04-agent/evidence.md). |
| [05 — Multi-agent](aim/05-multi-agent/requirements.md) | M01–M03 có bài làm, hai phiên trên nhánh riêng và kết quả tích hợp. [Minh chứng M01](aim/05-multi-agent/M01/summary.md). |
| [06 — Orchestrator](aim/06-orchestrator/requirements.md) | O01–O03 có bài làm và trace từ bài kiểm tra fixture. [Minh chứng O01](aim/06-orchestrator/O01/summary.md). |
| [07 — Workflow](aim/07-workflow/requirements.md) | Đã chuẩn bị tài liệu W01–W03, chưa triển khai. |
| [08 — Harness](aim/08-harness/requirements.md) | Đã chuẩn bị tài liệu H01–H02, chưa triển khai. |
| [09 — RAG](aim/09-rag/requirements.md) | Đã chuẩn bị tài liệu R01–R02, chưa triển khai. |

**Mốc bàn giao.** Prompt & Skill hiển thị 8/12. Phần tái cấu trúc và minh chứng đã được đưa lên GitHub tại [commit cd49fdf](https://github.com/minhtuan12c9/W1-AI/commit/cd49fdf1b54d8e7dfdaeb553c1f05853b09b56aa). Kết quả LLM lịch sử nằm trong [báo cáo run 4](aim/02-skill/shared/acceptance-criteria-extraction/evidence/run-4-results.md). Ứng dụng trong `source/` hiện ở giai đoạn định phạm vi.

**Điểm tiếp tục.** Khi chủ dự án giao bài tiếp theo, kiểm tra trạng thái rank và bắt đầu từ [T01](aim/03-tool-mcp/T01/exercise.md) nếu phù hợp. Khi mentor yêu cầu sửa bài cũ, vào thẳng checkpoint đó, đối chiếu nhận xét với minh chứng hiện có và cập nhật tóm tắt. Nếu dừng giữa chừng, ghi việc đang làm, thứ đã kiểm và bước tiếp theo ở dòng tiến độ tương ứng.
