---
id: platform.command-runtime.resource.status-diagnostics-operations-pattern
kind: spec-resource
status: draft
parent: platform.command-runtime
---

# Status, Diagnostics, And Operations Pattern

This pattern defines how modules expose exact backend failures, long-running progress, connection status, and health facts without leaking raw implementation noise into the shell.

## Ownership

| Layer | Owns |
|---|---|
| Backend module or package | Detects raw domain, library, driver, sidecar, and vendor facts. Captures raw exception data in server logs. |
| Command runtime | Normalizes diagnostics, command results, foreground operations, async jobs, cancellation, retry, and result targets. |
| Frontend shell | Owns generic hosts: Top Bar status slots, Panel tabs, progress dialogs, toasts, inspectors, and focus routing. |
| Feature module | Contributes provider-specific status, diagnostics panels, health panels, result renderers, labels, and target mapping. |

The shell must not know vendor libraries such as JT400, Playwright, Appium, Calcite, or Avatica. It renders registered contribution types and routes focus to declared targets.

## Diagnostic Contract

Backend diagnostics expose exact error identity without using stack traces as user-facing content.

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

Rules:

- Full stack traces stay in backend logs and diagnostic exports.
- User-facing diagnostics may include exact exception class, SQL state, vendor code, operation id, command id, target, and a precise message.
- `technicalDetail` is concise and bounded. It must not contain multi-frame stack traces.
- Every rejected command caused by backend/library failure returns either `ValidationIssue`, `BackendDiagnostic`, or both.
- Every diagnostic that refers to a visible object declares a target the shell can focus.
- Every diagnostic code is stable enough for tests and documentation.

## Progress Contract

Long-running work uses operation or async job state. Progress must reflect real backend phases and counts.

```ts
type ProgressState = {
  phase: string
  current?: number
  total?: number
  unit?: string
  message?: string
}
```

Rules:

- No fake percentages.
- If `total` is unknown, show phase and current count.
- Progress phases are module-declared strings documented in the module resource.
- Cancellation appears only when the backend supports cancellation at a safe boundary.
- Partial success uses `partial` job status or `succeeded` with warning diagnostics, not silent success.

## Shell Hosts

The shell owns these generic surfaces:

- Top Bar status slot for active connection, provider, sidecar, and job summary.
- Panel tabs for diagnostics, logs, jobs, results, and health.
- Progress dialog for blocking foreground operations.
- Toasts for operation/job start, success, failure, and cancellation.
- Secondary Side Bar inspector for selected object details.

Modules contribute content through contracts. The shell validates contribution kind, target region, command ids, result targets, and diagnostics target mappings.

## Event Bus Integration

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

Rules:

- Backend modules and packages may emit domain-specific internal events, but platform-facing contracts expose normalized event families.
- Panels render current store state. Panels are not the event transport.
- Shell stores consume normalized events and update connection, operation, job, diagnostics, health, and query-invalidation state.
- React Query invalidation comes from declared changed resources and normalized events, not ad hoc panel messages.
- The shell must not subscribe directly to vendor-specific event names such as `jt400.*`, `qsys2.*`, or `avatica.*`.

## Health Contract

Provider and sidecar health is status data, not layout.

```ts
type HealthState = {
  providerId: string
  status: 'unknown' | 'starting' | 'healthy' | 'degraded' | 'failed' | 'stopped'
  message?: string
  checks: HealthCheck[]
  actions: CommandAction[]
  updatedAt: string
}

type HealthCheck = {
  id: string
  label: string
  status: 'unknown' | 'passing' | 'warning' | 'failing'
  detail?: string
  target?: FocusTarget
}
```

Rules:

- Packages and sidecars provide health facts.
- Modules contribute health panels and labels.
- The shell renders the health host and action wiring.
- Health actions are declared commands.
