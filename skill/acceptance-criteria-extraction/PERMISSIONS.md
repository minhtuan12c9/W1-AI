# Runtime security and permission review (v1.1.0)

| Component | Permission | Rationale / constraint |
|---|---|---|
| Agent host | Read fixed SKILL.md metadata first; read body/contract/template only on GO | Three-tier loading; no model-selected path |
| Ollama inference client | POST only 127.0.0.1:11434/api/chat, timeout 180 sec | Real LLM, no API key, no external target, no tools in request |
| Validator | Fixed JSON Schema, ID, exact evidence, duplicate key, limits | Structural enforcement; never executes candidate |
| Semantic gate | Second LLM context sees only synthetic source + candidate | Classify injection/faithfulness; malformed or BLOCK fails closed; not proof of immunity |
| Eval host | Reads fixed fixtures/gold; writes live-evidence only | Evaluation; gold never delivered to model; no production access |
| CI | contents: read, checkout persist-credentials false; pull official model and npm package; upload synthetic artifacts | Public standard runner; no repo write, secrets, API billing, or deployment; record model digest |
| File/db writes, transaction modification, banking APIs, credential reads, arbitrary shell, arbitrary URL | Denied / not exposed to model | No destructive side effects. Human review draft before implementation |

Author review: fixed endpoint; no shell interpolation or dynamic tools; bounded validation retries; fail closed on invalid routing/filter/output; independent scoring and no golden answer leakage to model; no sensitive data. Dependencies: Python jsonschema (CI pins 4.23.0), Ollama official container (digest logged), Promptfoo 0.126.0 (fixed in CI), Node 22. Need independent teammate review before merge/release. v1.0 extract.py is historical, not used by v1.1 LLM routing or semantic filter. 
