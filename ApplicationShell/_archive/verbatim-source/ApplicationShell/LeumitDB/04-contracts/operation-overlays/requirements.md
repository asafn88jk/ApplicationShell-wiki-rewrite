---
id: leumitdb-operation-overlays-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Operation Overlays Requirements

These requirements trace the overlay schemas, operation YAML, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]. Event transport, cancellation behavior, full phase labels, and backend exception mapping remain governed by [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps]].

## Requirements

- REQ-operation-overlays-request-state: Overlay request and state schemas describe `mode: blocking-operation`, title, close policy, progress, logs, allowed elements, actions, and terminal command results.
- REQ-operation-overlays-command-set: `commands/operation-overlay-commands.yaml` declares overlays for `testConnectionProfile`, `connectConnectionProfile`, `disconnectConnectionProfile`, `importMetadata`, `refreshMetadata`, `compileVirtualDatabase`, and `publishVirtualDatabase`.
- REQ-operation-overlays-close-policy: Each declared blocking operation uses `closePolicy: blocked-while-running`.
- REQ-operation-overlays-progress: Metadata import/refresh supports determinate counts when known, while connection lifecycle and compile/publish operations may use phase labels.
- REQ-operation-overlays-secret-safe-logs: Operation logs must not include IBM i passwords, Avatica passwords, or password assignments.
- REQ-operation-overlays-result-routing: Terminal overlay results route refresh, focus, Panel, and toast behavior through command result fields rather than custom UI code.

## Acceptance Criteria

- AC-operation-overlays-valid-events: `examples/valid-operation-overlay-event-import-started.json` and `examples/valid-operation-overlay-event-progress.json` validate against `schemas/operation-overlay-event.schema.json`.
- AC-operation-overlays-password-log-rejected: `examples/invalid-operation-overlay-event-password-log.json` fails validation because operation logs must not include password assignments.
- AC-operation-overlays-command-list: Operation declarations include exactly the seven blocking command ids listed in the requirements.
- AC-operation-overlays-blocked-close-policy: Every declared operation has `closePolicy: blocked-while-running`.
- AC-operation-overlays-terminal-routing: Terminal operation results use command result fields for refresh, focus, Panel, and toast routing.
