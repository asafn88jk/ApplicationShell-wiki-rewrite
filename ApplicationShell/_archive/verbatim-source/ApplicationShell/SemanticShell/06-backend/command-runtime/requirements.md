---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Command Runtime Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/06-backend/command-runtime/spec|Command Runtime Spec]].

## Requirements

- REQ-command-declared-mutation: Every backend-changing action goes through a declared command.
- REQ-command-result-shape: Command handlers return `CommandResult`.
- REQ-command-validation-targets: Rejections return `ValidationIssue` entries with precise targets.
- REQ-command-preview-non-mutating: Preview commands return `previewed` or `rejected` and cannot mutate canonical state.
- REQ-command-apply-snapshot-first: Apply commands create a backup snapshot before durable mutation.
- REQ-command-apply-atomic: Apply commands commit all declared durable changes or reject without partial canonical writes.
- REQ-command-changed-resources: Applied commands return changed resources for every read model/projection consumers must refresh.
- REQ-command-platform-issues: Command results use platform `ValidationIssue`, not feature-local diagnostic shapes.
- REQ-command-backend-diagnostics: Backend/library failures map to `BackendDiagnostic` without exposing stack traces as primary UI messages.
- REQ-command-real-progress: Long-running operations and jobs report real phases and counts, never fake percentages.
- REQ-command-shell-hosts: The shell owns generic status, diagnostics, jobs, health, progress, toast, and inspector hosts; modules contribute content.
- REQ-command-event-bus-normalized: Event bus contracts expose normalized platform event families, not vendor-specific shell subscriptions.
- REQ-operation-foreground-scope: Foreground operations stay tied to one command and current user context.
- REQ-job-durable-scope: Durable, external, history-worthy, or batch work uses async jobs.
- REQ-modal-command-owned: Modals open only from command contracts or command results.
- REQ-connection-provider-states: Connection providers expose the generic state model.

## Acceptance Criteria

- AC-command-no-direct-mutation: Direct backend mutation outside command dispatch is rejected.
- AC-command-rejected-result: Rejected commands return issues and do not apply changes.
- AC-command-preview-no-snapshot: Preview command result does not include a snapshot and does not emit applied events.
- AC-command-apply-includes-snapshot: Applied command result includes a `SnapshotRef`.
- AC-command-apply-changed-resources: Applied command result lists changed resources and event ids.
- AC-command-feature-diagnostics-rejected: Feature-local diagnostics are mapped to platform validation issues.
- AC-command-no-stacktrace-primary-ui: A library exception returns diagnostic code, message, exception class, and operation id while stack frames remain in logs/export.
- AC-command-progress-phase: A long-running command reports a declared phase and current count.
- AC-command-event-store-routing: A normalized event updates the relevant shell store, and panels render from store state.
- AC-command-operation-started: Long-running foreground work returns `operationStarted`.
- AC-command-job-events: Async jobs emit `job.started`, `job.updated`, and `job.finished`.
- AC-command-modal-source: Modal opening without command contract/result is rejected.
