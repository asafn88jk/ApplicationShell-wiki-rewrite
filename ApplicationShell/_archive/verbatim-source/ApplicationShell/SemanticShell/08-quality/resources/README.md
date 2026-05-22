---
id: semanticshell-08-quality-resources
status: draft
kind: index
owner: SemanticShell
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# Resources

Curated local resource notes for specs in this section.

Rules:

- Use subfolders when a topic has multiple sources.
- One resource note references exactly one original source path.
- Resource notes adapt the useful model for these specs; they do not dump full donor files.
- Implementation-bearing specs link these notes instead of raw upstream paths.

Repeatable check:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
```

## Fixture classification

SemanticShell quality resources describe checker fixtures and contract examples only. They do not seed LeumitDB runtime state. Product no-mock runtime fixture readiness is tracked in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].
