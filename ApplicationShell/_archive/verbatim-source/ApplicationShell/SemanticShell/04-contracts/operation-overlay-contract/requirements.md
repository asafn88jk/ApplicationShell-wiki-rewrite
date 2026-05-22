---
id: operation-overlay-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Operation Overlay Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md]].

## Requirements

- REQ-operation-overlay-request: Operation overlay requests require `mode`, `title`, and `closePolicy`; optional progress, log, allowed elements, actions, and success auto-close use the declared schemas.
- REQ-operation-overlay-state: Operation overlay state records operation id, command id, activity id, title, running flag, close policy, logs, allowed elements, actions, and optional result.
- REQ-operation-overlay-event-catalog: The event catalog lists operation started, progress, log, succeeded, and failed events.
- REQ-operation-overlay-close-policy: `blocked-while-running` disables close while running and terminal events enable close.
- REQ-operation-overlay-action-shape: Dialog actions require `id` and `label`; variants and enabled states are limited to the declared enums.
- REQ-operation-overlay-open-routing-gaps: Disabled-command conflict detection and final routing model schemas remain outside this pack as recorded in open gaps.

## Acceptance Criteria

- AC-operation-overlay-valid-request-accepted: `valid-operation-overlay-request.json` validates against `operation-overlay-request.schema.json`.
- AC-operation-overlay-invalid-request-rejected: `invalid-operation-overlay-request.json` fails for invalid mode, close policy, allowed elements, and missing title.
- AC-operation-overlay-valid-event-accepted: `valid-operation-overlay-event.json` validates against `operation-overlay-event.schema.json`.
- AC-operation-overlay-invalid-event-rejected: `invalid-operation-overlay-event.json` fails when log level is outside the declared enum.
- AC-operation-overlay-close-policy-enforced: A blocked running operation cannot be closed until a terminal event enables close.
