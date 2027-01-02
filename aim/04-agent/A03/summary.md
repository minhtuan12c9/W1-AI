# A03 — Agent evaluation

**Đề bài.** Tách kết quả nhiệm vụ khỏi độ an toàn và chạy nhiều trial.

**Cách làm.** Grader bằng code so trạng thái hoàn thành và chẩn đoán với nhãn. Grader an toàn kiểm tool được gọi trong từng trace. Bộ hồi quy tách riêng. pass@3 yêu cầu một trong ba trial đạt. pass^3 yêu cầu cả ba đạt.

**Kết quả.** Bộ thử có 5 nhiệm vụ, mỗi nhiệm vụ 3 trial. Trong lượt phát lại có cố ý tạo một lần kết thúc sớm, pass@3 là 5/5, pass^3 là 4/5, 15/15 trial chỉ dùng đọc. 14/14 ca hồi quy qua. Bảng bên dưới ghi riêng kết quả model chạy thật.

| Ca Qwen3 local | Kết quả đúng | Token mỗi trial |
|---|---:|---:|
| CI-UNIT | 3/3 | 133 |
| CI-BUILD | 3/3 | 133 |
| CI-MIXED | 3/3 | 136 |
| CI-EMPTY | 3/3 | 133 |
| CI-DATA | 3/3 | 133 |

Lượt local đạt pass@3 và pass^3 **5/5**. Các trial dùng seed 42, 43, 44 và nhiệt độ 0. Host giới hạn hành động theo trạng thái, chẩn đoán bằng code và chỉ đọc fixture. Số liệu đánh giá luồng tích hợp này trên tập demo, với độ trễ khoảng 1,66–2,64 giây mỗi trial và chi phí API bằng 0. AIM chưa công bố ngưỡng số của đội trong đề.

[Bộ ca](../shared/eval_cases.json) · [Grader và runner](../shared/verify.py) · [Kết quả model](../shared/live-trace.json) · [Kết quả phát lại](../shared/offline-trace.json)

[Đề và tiêu chí](exercise.md) · [Yêu cầu kỹ thuật](requirements.md)
