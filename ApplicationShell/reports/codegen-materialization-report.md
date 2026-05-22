---
id: report.codegen-materialization
kind: report
owner: ApplicationShell
status: needs-review
proofStatus: needs-review
sourceMaterial:
- '[[_archive/verbatim-source/prompts/rewrite_as_wiki_prompt_v2]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Codegen Materialization Report

| Chain or target | Classification | Reason |
|---|---|---|
| [[codegen.leumitdb.frontend-api]] | current-generated-target | source/generator/target/consumers/freshness guardrail all exist |
| [[codegen.leumitdb.command-inventory]] | needs-review | generated target exists but source page now lives in archive; needs current source-home migration |
| [[codegen.docs.indexes]] | current-generated-target | source pages/generator/index targets/docs freshness guardrail exist |
| old ApplicationShell frontend/backend target files | stale-deleted-target | not treated as current implementation proof |
| old target-files.md and targets.yaml under archive | generated-surface intent or needs-review | preserved as source material only |
