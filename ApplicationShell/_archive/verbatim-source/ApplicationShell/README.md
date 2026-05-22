---
id: appshell-index
status: source-active
kind: index
owner: ApplicationShell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/README]]"
---

# ApplicationShell

ApplicationShell is the specification and source-material tree for the SemanticShell platform and the LeumitDB product.

## Current authority model

- `ApplicationShell/` contains product, platform, domain, flow, architecture, contract, frontend, backend, adapter, quality, and decision documentation.
- `implementations/leumitdb/` is the current executable implementation truth.
- Active implementation claims must be supported by deterministic guardrails under `implementations/leumitdb`, especially package scripts, contract-kernel checks, frontend/backend tests, dependency-cruiser, Semgrep, ArchUnit, and SHACL validation.
- Historical or restored documents are preserved as source material. They may contain high-value intent, but they are not current implementation proof by themselves.

## Bundles

- [[SemanticShell/README]] — reusable shell/workbench platform behavior.
- [[LeumitDB/README]] — first product built on SemanticShell.

## Reading order

1. [[spec-system]] for documentation and reconciliation rules.
2. [[implementation-guardrail-authority]] for current implementation authority.
3. [[SemanticShell/README]] for platform boundaries.
4. [[LeumitDB/README]] for product/domain boundaries.
5. `ApplicationShell/reports/semantic-reconciliation-report.md` for this reconciliation pass.

## Source material

The original uploaded `ApplicationShell` tree is preserved verbatim under:

- [[_archive/verbatim-reconciliation-source/ApplicationShell/README]]
