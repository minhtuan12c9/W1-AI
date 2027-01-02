# Rank Agent — Bài làm và cách kiểm tra

Bộ demo dùng log CI tự tạo để luyện Agent, Multi-agent và Orchestrator. Qwen3-0.6B-Q8_0 chạy CPU trên máy qua llama.cpp b13792. Tác vụ và thử nghiệm dùng tài nguyên local.

| Agent | Multi-agent | Orchestrator |
|---|---|---|
| [A01 Loop](A01/summary.md) | [M01 Phiên song song](../05-multi-agent/M01/summary.md) | [O01 Routing](../06-orchestrator/O01/summary.md) |
| [A02 Trạng thái](A02/summary.md) | [M02 Giao việc](../05-multi-agent/M02/summary.md) | [O02 Retry](../06-orchestrator/O02/summary.md) |
| [A03 Đánh giá](A03/summary.md) | [M03 Tích hợp](../05-multi-agent/M03/summary.md) | [O03 Tổng hợp](../06-orchestrator/O03/summary.md) |
| [A04 Runtime](A04/summary.md) | | |
| [A05 Ngữ cảnh](A05/summary.md) | | |
| [A06 Quyền](A06/summary.md) | | |
| [A07 Subagents](A07/summary.md) | | |
| [A08 Trace](A08/summary.md) | | |

## Chạy lại offline

Chạy ở gốc repo với Python 3.11.

```powershell
python -X utf8 aim/04-agent/shared/verify.py offline --output "$env:TEMP/agent-offline.json"
python -X utf8 aim/05-multi-agent/M03/reconcile.py
python -X utf8 aim/06-orchestrator/review.py
```

## Chạy lại với model local

Dùng [llama.cpp b13792](https://github.com/ggml-org/llama.cpp/releases/tag/b13792) và [Qwen3-0.6B-Q8_0](https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/tree/23749fefcc72300e3a2ad315e1317431b06b590a), SHA-256 `9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031`. Khởi chạy server trong thư mục runtime và chạy lệnh Python từ gốc repo.

```powershell
./llama-server.exe -m ./Qwen3-0.6B-Q8_0.gguf --host 127.0.0.1 --port 18153 -c 4096 -np 2 -t 6 -ngl 0
python -X utf8 aim/04-agent/shared/verify.py live --output "$env:TEMP/agent-live.json"
```

M01 gọi `parallel.py` với hai đường dẫn worktree trên nhánh `aim-agent-unit` và `aim-agent-build`. Chạy trong worktree thử nghiệm để xem các tệp kết quả thay đổi. [M01](../05-multi-agent/M01/summary.md)
