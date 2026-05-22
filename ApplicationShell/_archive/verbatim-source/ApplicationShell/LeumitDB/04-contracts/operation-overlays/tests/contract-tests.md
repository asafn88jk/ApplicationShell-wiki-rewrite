---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Operation Overlays Contract Tests

## Traceability checks

- TEST-operation-overlays-valid-events: Covers REQ-operation-overlays-request-state and AC-operation-overlays-valid-events by validating the valid started and progress event examples.
- TEST-operation-overlays-password-log: Covers REQ-operation-overlays-secret-safe-logs and AC-operation-overlays-password-log-rejected by expecting `examples/invalid-operation-overlay-event-password-log.json` to fail validation.
- TEST-operation-overlays-command-list: Covers REQ-operation-overlays-command-set and AC-operation-overlays-command-list by checking the exact command id list in `commands/operation-overlay-commands.yaml`.
- TEST-operation-overlays-close-policy: Covers REQ-operation-overlays-close-policy and AC-operation-overlays-blocked-close-policy by asserting every declared operation is blocked while running.
- TEST-operation-overlays-terminal-routing: Covers REQ-operation-overlays-result-routing and AC-operation-overlays-terminal-routing by checking terminal results use command result fields.

- Validate `examples/valid-operation-overlay-event-import-started.json` and `examples/valid-operation-overlay-event-progress.json` against `schemas/operation-overlay-event.schema.json` and expect success.
- Validate `examples/invalid-operation-overlay-event-password-log.json` against `schemas/operation-overlay-event.schema.json` and expect failure because operation logs must not include password assignments.
- Assert operation declarations include exactly `testConnectionProfile`, `connectConnectionProfile`, `disconnectConnectionProfile`, `importMetadata`, `refreshMetadata`, `compileVirtualDatabase`, and `publishVirtualDatabase`.
- Assert every declared operation has `closePolicy: blocked-while-running`.
- Assert metadata import/refresh progress supports determinate counts when known.
- Assert terminal operation results route refresh/focus/toast through command result fields rather than custom UI code.
