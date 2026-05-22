---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# App Shell Platform Tests

Required test scenarios for [[ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec|App Shell Platform Spec]].

- TEST-app-shell-valid-contract-startup: Platform starts with valid generated contracts.
- TEST-app-shell-invalid-contract-diagnostics: Invalid contracts fail startup with diagnostics.
- TEST-app-shell-module-isolation: Module contributions load without platform imports from modules.
- TEST-app-shell-empty-contribution-render: Generated frontend renders the shell with an empty contribution set.
