# S07 — Distribution and lifecycle

Owner: GitHub minhtuan12c9. Version: 1.0.0 (proposed). Location: project skill directory; copy the named directory to the host's supported project skill folder, e.g. .claude/skills/acceptance-criteria-extraction, after permission and compatibility review. Do not install into a global account without approval.

Release process: branch -> PR -> attach evaluation and changelog -> mentor/teammate checks scripts, permissions, native semantic trigger tests, team precision/recall thresholds and outcome scores -> merge only after human approval -> release/tag if approved. This PR is not itself a review sign-off. No production deployment.

Semantic version: MAJOR incompatible contract/workflow; MINOR backward-compatible new scope; PATCH fixes or description refinement. On each change rerun automated tests, add unseen/reviewer-held trigger and outcome cases, compare to previous version, record model/version/configuration when using live LLM. Roll back via a reviewed revert, not force-push. Deprecate when superseded or unsafe: owner records date, replacement, 30-day migration window (or immediate disable for security incident), removes from discovery after review, and retains evidence in Git history. Next review: before rollout and after any contract or security change. No retirement date applies to this unreleased proposal.
