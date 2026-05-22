---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# App Shell Platform Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec|App Shell Platform Spec]].

## Requirements

- REQ-app-shell-domain-neutral: The platform shell must not depend on domain modules.
- REQ-app-shell-runtime-adapter: Spring Boot is the v1 runtime adapter; core libraries stay framework-light.
- REQ-app-shell-contribution-boundary: Contributions edit contracts and handlers, not shell internals.

## Acceptance Criteria

- AC-app-shell-no-module-dependency: Platform specs and platform code do not depend on module specs or module code.
- AC-app-shell-empty-shell-starts: The shell starts with no enabled contribution modules.
- AC-app-shell-contribution-loads: A contribution module can register contracts without editing platform internals.
