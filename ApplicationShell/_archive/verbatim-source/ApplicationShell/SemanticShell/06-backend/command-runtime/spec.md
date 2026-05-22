---
id: platform.command-runtime
kind: platform-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.contract-kernel
compatibleWith:
  - platform.app-shell@0.1
owns:
  - backend/command-runtime/**
  - contracts/commands/**
  - contracts/jobs/**
  - ApplicationShell/SemanticShell/06-backend/command-runtime/**
doesNotOwn:
  - backend/modules/**
  - frontend/shell/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Command Runtime

## Purpose

Define backend command dispatch, preview/apply behavior, validation issue payloads, snapshot semantics, foreground operations, durable async jobs, modal policy, and connection provider state.

## Non-Goals

- It does not define module-specific command handlers.
- It does not allow frontend surfaces to mutate backend state directly.
- It does not make foreground operations durable job history.
- It does not make modals into workspaces.

## Owned Paths

```text
backend/command-runtime/**
contracts/commands/**
contracts/jobs/**
ApplicationShell/SemanticShell/06-backend/command-runtime/**
```

## Dependencies

The runtime depends on platform contracts and validation types. Modules contribute command handlers, providers, and jobs through declared contracts.

## Contracts

Every backend-changing action goes through a declared command.

Command result:

```ts
type CommandResult = {
  status: 'previewed' | 'applied' | 'rejected' | 'operationStarted'
  message?: string
  changed?: ChangedResource[]
  issues?: ValidationIssue[]
  snapshot?: SnapshotRef
  preview?: PreviewTarget
  operationId?: string
  jobId?: string
  toast?: ToastSpec
  focus?: FocusTarget
  panel?: PanelTarget
}
```

Validation issue:

```ts
type ValidationIssue = {
  id: string
  severity: 'info' | 'warning' | 'error'
  level: 'hint' | 'blocker'
  source: 'local' | 'contract' | 'command' | 'shacl' | 'automation'
  code: string
  message: string
  target: ValidationTarget
  fixCommandId?: string
}
```

Targets include graph nodes/edges/handles/connections, editor ranges, table rows/cells, form fields, commands, model objects, and panel rows.

Backend diagnostic:

```ts
type BackendDiagnostic = {
  id: string
  source:
    | 'jt400'
    | 'jdbc'
    | 'qsys2'
    | 'calcite'
    | 'avatica'
    | 'playwright'
    | 'appium'
    | 'command'
    | 'sidecar'
  severity: 'info' | 'warning' | 'error'
  code: string
  message: string
  technicalDetail?: string
  vendorCode?: string
  sqlState?: string
  exceptionClass?: string
  operationId?: string
  target?: ValidationTarget
  retryable: boolean
  timestamp: string
}
```

Stack traces are backend log and diagnostic export content. They are not primary user-facing diagnostic messages.

Snapshot reference:

```ts
type SnapshotRef = {
  id: string
  targetType: string
  targetId: string
  createdAt: string
  reason: 'beforeApply'
}
```

Changed resource:

```ts
type ChangedResource = {
  type: string
  id: string
  change: 'created' | 'updated' | 'deleted' | 'replaced'
  eventId?: string
}
```

Preview target:

```ts
type PreviewTarget = {
  type: string
  id: string
  artifactRef?: string
}
```

## Command Lifecycle

All command execution follows the same top-level lifecycle.

```text
receive command request
  -> resolve command contract
  -> validate argument shape
  -> resolve draft payload or saved draft id
  -> route by command kind
```

Preview command:

```text
validate args
  -> run preview handler
  -> run configured validation
  -> return status=previewed or status=rejected
  -> no snapshot
  -> no canonical mutation
  -> no applied event
```

Apply command:

```text
validate args
  -> create backup snapshot
  -> run apply handler in transaction boundary
  -> run configured validation
  -> commit all durable changes or reject
  -> emit declared event ids
  -> return status=applied with snapshot + changed resources
```

Rejected command:

```text
validation or handler rejects
  -> no canonical mutation after rejection
  -> return status=rejected
  -> include one or more ValidationIssue entries
  -> include focus/panel target when available
```

Long-running foreground command:

```text
validate args
  -> create operation state
  -> return status=operationStarted
  -> update operation until succeeded/failed/cancelled
```

Durable/background command:

```text
validate args
  -> create async job
  -> return status=operationStarted with jobId
  -> job emits lifecycle events
```

## Runtime Rules

- Preview never writes backup snapshots.
- Preview never emits applied events.
- Apply always writes a backup snapshot before the first durable mutation.
- Apply either commits all declared durable changes or rejects with no partial canonical writes.
- Backend validation is authoritative even when generated frontend hints exist.
- A command result must use platform `ValidationIssue`, not feature-local diagnostic shapes.
- A command result must list changed resources for every read model/projection that consumers must refresh.
- Events emitted by a command must be declared by its command contract.
- Handler exceptions are mapped to rejected command results unless the runtime itself is unavailable.

## Event Bus

The event bus carries state changes and invalidation signals. It does not carry shell-specific rendering commands.

Platform-facing event families:

```text
connection.check.started
connection.check.updated
connection.check.finished
health.check.started
health.check.updated
health.check.finished
operation.started
operation.updated
operation.finished
job.started
job.updated
job.finished
diagnostic.recorded
diagnostic.cleared
```

Backend modules and packages may use domain-specific internal events. Platform-facing contracts expose normalized event families. The shell consumes normalized stores for connection, operation, job, diagnostics, health, and query invalidation; it must not subscribe directly to vendor-specific events.

## Operations

```ts
type OperationState = {
  id: string
  type: string
  status: 'queued' | 'running' | 'succeeded' | 'failed' | 'cancelled'
  phase?: string
  progress?: { current: number; total: number }
  cancellable: boolean
  issues?: ValidationIssue[]
  diagnostics?: BackendDiagnostic[]
  result?: CommandResult
}
```

Operations power connect, metadata fetch, document normalization, preview generation, large validation, and apply.

An operation is foreground work tied to one command and current user context. If work must survive navigation, appear in history, wait for an external tool, produce multiple review artifacts, or run as a batch, model it as an async job instead. A long-running command may return `operationStarted` with a job target.

## Async Jobs

Separate operations from jobs:

```text
Operation = foreground command-local long-running work
Async Job = durable/background/batch/external work visible in queue/history
```

Async jobs support relay handoffs, mining runs, AI artifact generation, document batches, automation/e2e runs, and long metadata import jobs.

Async job state:

```ts
type AsyncJob = {
  id: string
  type: string
  title: string
  status:
    | 'queued'
    | 'needsApproval'
    | 'waitingForExternalApp'
    | 'running'
    | 'partial'
    | 'succeeded'
    | 'failed'
    | 'cancelled'
    | 'rejected'
  message?: string
  progress?: { current: number; total: number }
  createdAt: string
  updatedAt: string
  startedAt?: string
  finishedAt?: string
  providerId: string
  issues?: ValidationIssue[]
  actions: JobAction[]
  resultTargets?: FocusTarget[]
}
```

Shell support:

- Top Bar compact job status across providers.
- Panel generic Jobs surface with queue, active jobs, history, filters.
- Progress Dialog for foreground blocking jobs.
- Toasts for job started/succeeded/failed.
- Commands for approve, cancel, retry, reconcile, open result, view diagnostics.
- Events: `job.started`, `job.updated`, `job.finished`.

## Modal Policy

Allowed modal kinds:

```text
confirmation
parameterForm
picker
credential
progress
blockingError
settings
```

Modals open only from command contracts or command results. They return command args, a selection, or an operation state. They do not become workspaces.

Picker dialogs are valid for bounded selection, such as choosing an L0 object for an L1 projection. They return a value to the invoking draft, not to global shell selection.

Progress dialogs are valid for blocking foreground operations, including IBM i connect and metadata fetch.

Progress behavior:

- Success shows a completion state for 600-1000ms, then closes.
- Error stays open.
- Warning stays open unless persisted in the Panel.
- Cancel shows cancelling/cancelled state.
- No fake progress percentages.
- Long-running operations report real phase names declared by the module.

## Connections

Use a generic Connection Provider contract. IBM i implements it as a reference module.

Generic states:

```text
unknown
disconnected
connecting
connected
degraded
failed
disconnecting
```

Top Bar shows compact active connection status. Click opens provider status/menu. Connect may open credential/parameter dialogs and then a progress dialog. Failure shows toast plus diagnostics target.

## Backend Contribution

The runtime dispatches command handlers, creates snapshots, creates operation/job state, validates command args, maps validation issues, emits declared events, and returns command results.

## Frontend Contribution

Generated command dispatch, modals, toasts, operation progress, jobs panel, and diagnostics focusing are driven by command results and job events.

## Validation And Testing

Required tests:

- backend mutation requires a declared command
- rejected commands return validation issues with targets
- preview commands return `previewed` without snapshots or applied events
- apply commands create a snapshot before mutation
- apply commands return changed resources and emitted events
- long-running command can return `operationStarted`
- durable external work is represented as async jobs
- modals open only from command contracts or command results
- connection providers expose generic connection states

## Generated Docs

Generate docs for command schemas, operation types, async job providers, modal contracts, connection providers, and validation issue codes.

## Compatibility

Targets `platform.app-shell@0.1`.
