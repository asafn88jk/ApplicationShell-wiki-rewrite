---
id: event-bus-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Event Bus Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md]].

## Requirements

- REQ-event-bus-envelope: ShellEventEnvelope requires `id`, `type`, `timestamp`, `source`, and `payload`; `timestamp` uses JSON Schema `date-time`.
- REQ-event-bus-base-event-map: The event catalog lists the current base SemanticShell events for activity, selection, command, overlay, panel, toast, and operation routing.
- REQ-event-bus-non-storage: Events do not replace command results, do not store app data, and handlers must tolerate missing or late events.
- REQ-event-bus-extension-boundary: Product-prefixed event registration remains outside this pack as recorded in open gaps.

## Acceptance Criteria

- AC-event-bus-valid-event-accepted: `valid-shell-event.json` validates against `shell-event.schema.json`.
- AC-event-bus-invalid-toast-rejected: `invalid-shell-event.json` fails because the toast payload is missing `message` and `timestamp` is not `date-time`.
- AC-event-bus-catalog-rules-present: `event-types.yaml` keeps the current base event list and non-storage rules.
