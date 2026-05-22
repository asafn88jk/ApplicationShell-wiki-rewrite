---
id: module.ibmi-calcite-workbench.resource.jt400-diagnostics-and-progress
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
dependsOn:
  - platform.command-runtime.resource.status-diagnostics-operations-pattern
sourceMaterial:
  - materials/jetv3_ibmi_research_pack/01_condensed_reference/ibmi_connection_and_ports.md
  - materials/jetv3_ibmi_research_pack/01_condensed_reference/jtopen_jt400_overview.md
  - materials/jetv3_ibmi_research_pack/03_jt400_examples/java/com/jetv3/ibmi/examples/ConnectionDiagnostics.java
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
---

# JT400 Diagnostics And Progress

The IBM i workbench exposes exact JT400, JDBC, QSYS2, Calcite, and Avatica facts through structured diagnostics and progress state. Raw Java stack traces are not primary UI content.

## Diagnostic Sources

IBM i diagnostics use these source values:

| Source | Meaning |
|---|---|
| `jt400` | JTOpen/Toolbox object, host-server, command, record-format, file, text conversion, or native access failure. |
| `jdbc` | DB2 for i JDBC connection or query failure. |
| `qsys2` | QSYS2 catalog query shape, availability, permission, or result issue. |
| `calcite` | Calcite schema, type, planning, validation, or execution issue. |
| `avatica` | Avatica server, remote JDBC, or sidecar transport issue. |
| `sidecar` | Local sidecar process health, startup, shutdown, port binding, or IPC issue. |

## User-Facing Error Rule

The UI shows exact error identity without stack frames:

- operation or job id
- source
- stable diagnostic code
- exception class when available
- SQL state when available
- vendor code when available
- IBM i object target when available
- retryable flag
- concise message
- bounded technical detail

Full Java stack traces stay in backend logs and diagnostic export artifacts.

## Connection Diagnostics

Connection diagnostics are a foreground operation launched from the connection profile or Top Bar status menu.

Required checks:

- sign-on/authentication
- JDBC metadata query
- QSYS2 catalog query
- remote command call
- native record-level access
- text field metadata visibility

Each check reports `passing`, `warning`, or `failing`, plus the relevant host-server capability or port when known. The UI must not reduce these checks to a single green/red state.

## Metadata Import Progress

Small metadata imports use a foreground operation. Large imports use an async job.

Required phases:

```text
connect
queryCatalog
fetchMembers
fetchRecordFormats
fetchFields
importSqlVisibleColumns
buildSnapshot
validateSnapshot
```

Progress units:

- libraries
- files
- members
- record formats
- fields
- warnings

When totals are unknown, progress reports phase and current count. Percentages require a known total.

## Panel Contributions

The IBM i workbench contributes these shell panels:

- Connection Diagnostics panel
- Metadata Import progress and results panel
- IBM i Diagnostics panel
- Metadata Snapshot warnings panel
- Virtual DB Health panel

Panel rows target IBM i model objects when possible: connection profile, library, file, member, record format, field, access path, metadata snapshot, virtual DB package, Calcite schema, Avatica endpoint, or sidecar process.

## Event Bus Mapping

The IBM i module maps JT400, JDBC, QSYS2, Calcite, Avatica, and sidecar facts into normalized platform events before the shell sees them.

Example mappings:

| Domain fact | Platform event |
|---|---|
| sign-on probe started | `connection.check.started` |
| JDBC metadata probe failed | `connection.check.updated` plus `diagnostic.recorded` |
| QSYS2 catalog warning | `diagnostic.recorded` |
| metadata import phase advanced | `operation.updated` or `job.updated` |
| metadata snapshot completed | `operation.finished` or `job.finished` |
| sidecar health changed | `health.check.updated` |
| Avatica endpoint failed | `health.check.updated` plus `diagnostic.recorded` |
| Calcite schema loaded | `health.check.updated` |

The shell reads normalized connection, diagnostics, health, operation, and job stores. It must not subscribe directly to `jt400`, `jdbc`, `qsys2`, `calcite`, `avatica`, or `sidecar` event names.

## Sidecar And Virtual DB Health

The virtual DB package provides Calcite, Avatica, and sidecar health facts. The IBM i workbench contributes labels, actions, and panel rows for those facts.

Required health checks:

- sidecar process state
- Avatica endpoint availability
- Calcite schema load state
- last metadata snapshot id
- active package id
- last validation result

Required actions:

- open diagnostics
- retry health check
- restart sidecar when supported
- open package
- open logs or diagnostic export when available
