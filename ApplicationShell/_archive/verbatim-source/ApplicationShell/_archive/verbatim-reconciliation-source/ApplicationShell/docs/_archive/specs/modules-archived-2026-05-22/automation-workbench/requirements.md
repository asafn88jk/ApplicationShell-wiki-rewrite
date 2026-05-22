# Automation Workbench Module Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/modules/automation-workbench/spec|Automation Workbench Module Spec]].

## Requirements

- REQ-automation-product-runtime: Product automation runtime is separate from external CI E2E.
- REQ-automation-shell-primitives: The module uses shell primitives for authoring and review.
- REQ-automation-durable-jobs: Automation runs expose durable async job state.
- REQ-automation-artifacts-editors: Generated artifacts open through registered editors.

## Acceptance Criteria

- AC-automation-jobs-state: Automation jobs expose durable job state.
- AC-automation-artifact-editor: Generated artifacts can be opened through registered editors.
- AC-automation-gauge-language-module: Gauge/spec authoring uses code editor language modules.
- AC-automation-playwright-diagnostics: Playwright coordination reports validation issues and result targets.
