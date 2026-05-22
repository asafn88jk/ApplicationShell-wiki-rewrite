---
id: semanticshell-04-contracts-resources
status: draft
kind: index
owner: SemanticShell
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# Contract Resources

No contract-section resource notes are needed yet.

Current contract specs either stand alone or consume the shared architecture guide below.

## Cross-section resources used

| Resource | Consuming specs | Use |
|---|---|---|
| [[ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | graph surface implementation navigation |

## Rules

- Add a resource here only when a contract spec consumes contract-specific implementation material that is not already closer to an architecture or frontend spec.
- Prefer local compilation guides for contracts that need several leaves.
- One leaf resource references exactly one original source path.
- Contract specs link local resources instead of raw upstream paths.
