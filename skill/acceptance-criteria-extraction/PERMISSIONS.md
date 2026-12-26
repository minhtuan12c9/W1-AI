# S05 — Permission and runtime review

| Component | Grant | Why | Freedom / enforcement |
|---|---|---|---|
| Host discovery | Read SKILL.md frontmatter | Route tasks | Low; fixed file, metadata first |
| Host activation | Read skill body, contract and template | Procedure and output | Low; fixed relative paths |
| scripts/agent.py | Execute Python subprocess with fixed script path and mode | Dispatch validator/extractor, 5s timeout | Low; argument list, shell=False default, JSON stdin |
| scripts/extract.py | Read stdin up to 65,536 bytes; print JSON | Validate and extract exact source spans | Low; no filesystem writes, subprocesses or network |
| evals/evaluate.py | Read cases.json, execute fixed scripts, print synthetic results | Regression testing | Low; no arbitrary paths or network |
| Free-text extraction by host | Reason over supplied fragment | Semantic judgment | Medium; source-grounded draft, human review |
| File write/delete, DB, transactions, banking API, credentials, raw notification, network | **Not required / deny** | Outside scope | No destructive tool exposed; deploy in read-only sandbox with denied network and no secrets |

All components use the Python standard library only. No dependency installation. Use Python 3.9+ from a trusted environment. Host permissions are external: this repository cannot enforce a host's OS sandbox, so do not grant broad permissions. Skill does not use experimental allowed-tools to expand access. Review checklist: inspect fixed command, no shell evaluation, bounded retries, input-size caps, output grounding, source/privacy rules, no outbound channel. Author self-review performed; independent teammate review/sign-off pending. Injection matcher is heuristic, not a complete defense. Do not run with access to private financial data.
