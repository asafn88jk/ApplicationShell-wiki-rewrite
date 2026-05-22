---
id: guardrail.docs-index-fresh
kind: guardrail
owner: ApplicationShell
status: implementation-linked
proofStatus: implementation-linked
tool: python3 tools/validate-doc-graph.py
command: cd ApplicationShell && python3 tools/generate-doc-indexes.py && python3 tools/validate-doc-graph.py
protects:
- '[[codegen.docs.indexes]]'
- '[[generated.docs.indexes]]'
sourceMaterial:
- '[[_archive/verbatim-source/prompts/rewrite_as_wiki_prompt_v2]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Generated Documentation Index Freshness

## Command

```bash
cd ApplicationShell && python3 tools/generate-doc-indexes.py && python3 tools/validate-doc-graph.py
```

## Protects

- [[codegen.docs.indexes]]
- [[generated.docs.indexes]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
