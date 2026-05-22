---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# Command Runtime Tests

Required test scenarios for [[ApplicationShell/SemanticShell/06-backend/command-runtime/spec|Command Runtime Spec]].

- TEST-command-declared-mutation: Backend mutation requires a declared command.
- TEST-command-rejected-validation-issues: Rejected commands return validation issues with targets.
- TEST-command-preview-non-mutating: Preview commands return `previewed` without snapshot, changed resources, or applied event.
- TEST-command-apply-snapshot-first: Apply commands create a backup snapshot before the first durable mutation.
- TEST-command-apply-atomic-rejection: Apply command rejection leaves canonical state unchanged.
- TEST-command-applied-changed-resources: Applied commands return changed resources with event ids.
- TEST-command-feature-diagnostics-mapped: Feature-local diagnostics are mapped to platform `ValidationIssue`.
- TEST-command-backend-diagnostic-shape: Backend exception maps to `BackendDiagnostic` with code, message, exception class, retryable flag, and no stack frames in primary UI payload.
- TEST-command-real-progress: Long-running operation reports declared phase and real count without fabricated percentage.
- TEST-command-shell-host-registration: Module diagnostics and health panels register into shell-owned hosts through contracts.
- TEST-command-event-bus-normalized-routing: Normalized events update connection, operation, job, diagnostics, health, or query invalidation stores without shell subscriptions to vendor-specific events.
- TEST-command-operation-started: Long-running command can return `operationStarted`.
- TEST-command-async-job-durable: Durable external work is represented as async jobs.
- TEST-command-modal-source: Modals open only from command contracts or command results.
- TEST-command-connection-provider-states: Connection providers expose generic connection states.
