---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Client Integration Requirements

- REQ-client-command-adapter: Clients dispatch backend-changing actions through declared command adapters.
- REQ-client-correlation: Every adapter request carries a correlation id visible in logs and diagnostics.
- REQ-client-abort: Adapter calls accept an abort signal and surface cancellation as a typed client error.
- REQ-client-error-map: Transport, validation, and backend diagnostic failures map to typed client errors.
