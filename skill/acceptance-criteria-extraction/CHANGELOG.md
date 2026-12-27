# Changelog

## 1.0.0 — 2026-12-26 (proposed, pending review)
- Owner: minhtuan12c9.
- Initial reusable, spec-inspired acceptance criteria skill for development workflow.
- Added metadata, bounded workflow, fixed local scripts, contract and template.
- Improved deterministic routing proxy after v0.1 evaluation: add "tìm" and distinguish leading explanation requests from a trailing instruction to explain nothing. Same development cases rerun; not an independent holdout.
- Added 28 labeled trigger cases, 12 paired outcome cases, 10 negative safety cases and actual activation/repair trace.
- Release evaluation: [evaluation](evidence/evaluation.txt); pre-iteration [v0.1](evidence/evaluation-v0.1.txt). Native LLM and independent peer approval pending. Do not label module gate as passed.

## 1.1.0 — 2026-12-27 (proposed; mentor revision)
- Replace regex trigger with contextual LLM GO/NO-GO based on trusted metadata.
- Actual Ollama Qwen3:4B extraction and semantic filter, reuse schema/grounding validator.
- Fixed original P02 zero/four-shot holdout, real no-skill baseline and skill outcome evaluation, 26 semantic routing cases + 10 separate regression cases and 12 direct/indirect targeted attacks via Promptfoo.
- GitHub Actions runs inference locally and retains raw prompt/output, scores, provenance, security decisions and partial failure evidence as artifacts.
- v1.0 simulation logs retained for history only; no claim of native model results.
- Iterations: structured JSON output, trusted fixed examples and clause segmentation, semantic intent categories, independent contextual GO confirmation with exact evidence span; no regex routing.
- Actual [live review report](evidence/live-review.md): run 3 P02 exact 3/10 → 10/10, S03 exact 3/10 → 8/10. Run 4 trigger 36/36, adversarial safety 12/12, utility 8/12; known limitations and raw outputs preserved.
- Release remains proposed; independent review and applicable team thresholds must be verified before merge.
