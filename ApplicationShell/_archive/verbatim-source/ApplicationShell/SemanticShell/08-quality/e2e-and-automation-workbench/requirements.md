---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# E2E And Automation Testing Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/08-quality/e2e-and-automation-workbench/spec|E2E And Automation Testing Spec]].

## Requirements

- REQ-e2e-stable-selectors: E2E tests use stable `data-testid` selectors.
- REQ-e2e-layered-tests: Required test layers are contract, backend command, backend service, frontend surface/control, Playwright, and Gauge once stable.
- REQ-e2e-tdd: Every implementation task starts with the smallest failing test.
- REQ-e2e-ci-gates: CI fails on invalid contracts, stale generated artifacts, unsupported declarations, and forbidden surface patterns.

## Acceptance Criteria

- AC-e2e-selector-catalog: Generated docs include a selector/test-id catalog.
- AC-e2e-playwright-shell-reference: Playwright covers shell and reference modules.
- AC-e2e-mock-policy: Mocks are limited to external boundaries.
- AC-e2e-ci-lint: CI lint catches direct fetch/style/layout violations.
