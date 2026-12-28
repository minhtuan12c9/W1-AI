# S05 — Script và quyền thực thi

**Yêu cầu.** Đóng gói script do host gọi, có hợp đồng đầu vào và đầu ra, giới hạn quyền và hành vi khi lỗi.

**Đã làm.** Giữ `extract.py` làm minh chứng cho nguyên mẫu offline. Pipeline v1.1 dùng `agent.py` với inference qua Ollama trên loopback và validator Python cố định. Ghi rõ quyền đọc tài nguyên, phạm vi ghi kết quả đánh giá và những thao tác tài chính nằm ngoài quyền của skill. [Script hiện hành](../shared/acceptance-criteria-extraction/scripts/agent.py) · [Script nguyên mẫu](../shared/acceptance-criteria-extraction/scripts/extract.py) · [Ma trận quyền](../shared/acceptance-criteria-extraction/PERMISSIONS.md)

**Minh chứng.** Trace offline ghi một lần script tạo kết quả, validator từ chối bản nháp lỗi và luồng sửa thành công. [Trace](../shared/acceptance-criteria-extraction/evidence/activation-and-repair.txt)
