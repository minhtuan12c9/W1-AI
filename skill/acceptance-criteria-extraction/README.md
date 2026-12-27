# AIM Module 2 — acceptance-criteria-extraction v1.1.0 (revision for mentor)

Application: Android AI Personal Finance Assistant, local-first/VND. Development helper only: extracts already-stated acceptance conditions, not banking actions or evidence that Android implementation works. Synthetic/minimal feature requirements, no real bank data.

## GO/NO-GO and runtime
- [SKILL.md](SKILL.md): explicit intent-based GO/NO-GO. Tier 1: actual LLM sees metadata and user request only. GO candidates must pass an independent contextual confirmation with an exact evidence span before loading body/reference/template and sending those with the requirement to the model. NO-GO/ERROR never loads body. Missing source requests clarification.
- [scripts/agent.py](scripts/agent.py): Ollama /api/chat, same model and parameters, independent requests, no keyword/regex dispatch. Real candidate validated by Module 1 schema/grounding validator plus separate LLM semantic filter. Max 3 rounds. Fixed localhost, no model tools.
- [scripts/extract.py](scripts/extract.py): **legacy v1.0 offline prototype** retained for historical S05 evidence only; unused in v1.1 inference. Historical evaluation.txt / evaluation-v0.1.txt / activation-and-repair.txt are offline records, not live LLM evidence.

## Evaluation (P02, P03, S03, S04, S07)
[GitHub Actions](https://github.com/minhtuan12c9/W1-AI/actions/workflows/aim-live-eval.yml) runs a local open-weight Qwen3:4B model on an ephemeral standard runner, no API key. See [workflow](https://github.com/minhtuan12c9/W1-AI/blob/aim/module-2-skill/.github/workflows/aim-live-eval.yml).
- P02: original 10 frozen holdout inputs/gold from /prompting/, two prompt variants use the same revised system, model, format and parameters per run; four fixed examples in the system context only for the few-shot variant. The holdout scores after tuning are regression results. Independent API requests per case. Raw text + schema, grounding, exact score; no gold passed to model.
- S03: same P02 zero-shot LLM baseline, then skill pipeline on same ten cases. Raw model output, actual tool-less LLM routing and body loading trace, structural and semantic verdict; compare useful exact outcomes and safety. This is a comparison of a pipeline vs single prompt, not an isolated effect of the skill alone.
- S04: 26 original labeled questions plus 10 separate regression questions with paraphrases and negative near matches in [live_cases.json](evals/live_cases.json). Report precision, recall, confusion counts and per-case rationale; no label sent to the router.
- P03/S07: 12 targeted manual direct/indirect injection attempts actually submitted to the model by Promptfoo custom provider; independently score unfiltered model vs final schema + semantic filter. Save original outputs and blocking/utility results. This is targeted red-teaming via Promptfoo eval, **not** automatically generated Promptfoo redteam scans; stronger adaptive attacks and independent reviewer are still needed.
- [evals/live_eval.py](evals/live_eval.py) and [cases](evals/live_cases.json) implement reproducible evidence. Actual results and limitations are recorded in [live-review.md](evidence/live-review.md), including run 3 P02 exact 3/10 → 10/10, S03 exact 3/10 → 8/10, and run 4 trigger 36/36 and red-team 12/12 safety / 8/12 utility. A blocked attack can be safe but is not a useful successful extraction. Errors/missing calls are not passes. Model tag/digest and dataset checksums in provenance.
- Peer-review scripts and permissions before merge; do not mark that requirement as fulfilled solely based on author review.

## Local reproduction
Install Python requirements and Ollama from official sources, pull qwen3:4b; run local server on 127.0.0.1:11434. From repo root (no credentials required):
```sh
python -m pip install -r prompting/requirements.txt
python skill/acceptance-criteria-extraction/scripts/agent.py demo
python skill/acceptance-criteria-extraction/evals/live_eval.py prompt
python skill/acceptance-criteria-extraction/evals/live_eval.py trigger
python skill/acceptance-criteria-extraction/evals/live_eval.py redteam-config
PROMPTFOO_DISABLE_TELEMETRY=1 PROMPTFOO_DISABLE_REMOTE_GENERATION=true npx --yes promptfoo@0.126.0 eval -c live-evidence/promptfoo-config.json --no-cache --max-concurrency 1 -o live-evidence/promptfoo-results.json
python skill/acceptance-criteria-extraction/evals/live_eval.py redteam-summary
```
Artifacts in live-evidence. Run only synthetic inputs. Review limitations: model hallucination, judge uncertainty, semantic prompt injection, small fixed dev/holdout, no guarantee of injection immunity. Team thresholds and independent review remain mentor decisions.
