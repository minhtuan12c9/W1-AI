# M01 — Agent multiplexing

**Đề bài.** Chạy hai phiên CI độc lập với branch và worktree riêng.

**Cách làm.** Process unit chỉ nhận log unit và ghi `unit-session.json`. Process build chỉ nhận log build và ghi `build-session.json`. Script chạy đồng thời và xác minh hai nhãn trước khi gộp.

**Kết quả.** Hai phiên có khoảng thời gian thực thi chồng nhau. Mỗi nhánh đóng góp đúng một tệp riêng. Kết quả gộp xác nhận cả hai nguyên nhân của CI-MIXED.

[Nhánh unit](https://github.com/minhtuan12c9/W1-AI/tree/aim-agent-unit) · [Nhánh build](https://github.com/minhtuan12c9/W1-AI/tree/aim-agent-build) · [Bản unit](unit-session.json) · [Bản build](build-session.json) · [Log tích hợp](integration.json) · [Script](parallel.py)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
