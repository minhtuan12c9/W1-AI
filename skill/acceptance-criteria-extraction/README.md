# AIM Training – Skill: acceptance-criteria-extraction

Reusable development skill for AI Personal Finance Assistant (Android, Vietnamese/VND, local-first). It follows Module 1's acceptance-criteria JSON contract rather than acting on real transactions. Uses synthetic or minimally excerpted requirements only; it is not an Android implementation.

## Reproduce
From this directory, Python 3.9+ (stdlib only):
```sh
python scripts/agent.py --demo
python evals/evaluate.py
```

## Submission map
- S01: [SKILL.md](SKILL.md), [activation trace](evidence/activation-and-repair.txt), [contract](references/contract.md). Three-tier loading in reference harness, not native LLM. 
- S03: [cases](evals/cases.json), [actual results](evidence/evaluation.txt), [v0.1 pre-iteration results](evidence/evaluation-v0.1.txt).
- S04: [description](SKILL.md), [trigger questions + actual activations](evidence/evaluation.txt).
- S05: [script](scripts/extract.py), [permissions](PERMISSIONS.md).
- S06: [instructions](SKILL.md), [actual validation repair log](evidence/activation-and-repair.txt).
- S07: [changelog](CHANGELOG.md), [lifecycle](LIFECYCLE.md), PR review with results.

## Results and limits
The deterministic reference agent reads frontmatter, routes by a documented keyword proxy, loads the body/resources, then calls fixed Python scripts. It is not a live LLM or native host skill activation. The 28 labeled trigger cases are a development set; v0.1 and 1.0 rerun on the same labels, so do not infer generalization or claim independent holdout. Baseline is a minimal generic last-column extraction without the skill, not an LLM A/B. Twelve outcome cases test a limited structured table format, gold spans derived from synthetic/excerpted requirements; they are not unseen independent LLM output. Exact match is strict JSON object equality. Safety checks cover listed errors only. For free-form text the host must exercise judgment and validate; this script intentionally refuses unsupported formats. Review before deployment. Team threshold, independent live-model comparison and teammate review remain pending.

For native evaluation, install the directory in an authorized local skill host, run each labeled prompt in a fresh session with no label visible, retain activation trace/screenshot, run both no-skill and skill configurations with same model/settings on reviewer-owned cases, compute precision TP/(TP+FP), recall TP/(TP+FN), exact outcome, and attach results to PR.
