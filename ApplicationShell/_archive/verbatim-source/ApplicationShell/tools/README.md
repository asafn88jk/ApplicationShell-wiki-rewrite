---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# ApplicationShell Tools

This directory contains validators for the ApplicationShell specification source tree only.

Allowed scope:

- `ApplicationShell/SemanticShell/**`
- `ApplicationShell/LeumitDB/**`
- `ApplicationShell/spec-system.md`
- `ApplicationShell/implementation-guardrail-authority.md`

Not allowed here:

- implementation-product readiness checks;
- LeumitDB runtime contract-kernel checks;
- repository-wide stale documentation checks.

Current homes for those gates:

- product readiness: `tools/product-readiness/`
- repo documentation guardrails: `tools/docs-guardrails/`
- LeumitDB implementation contract kernel: `implementations/leumitdb/tools/contract-kernel/`
