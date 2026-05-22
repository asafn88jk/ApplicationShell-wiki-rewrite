---
id: report.implementation-drift
kind: report
owner: ApplicationShell
status: needs-review
proofStatus: needs-review
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# Implementation Drift Report

| Item | Path or ID | Classification | Notes |
|---|---|---|---|
| Legacy local command IDs | `updateConnectionProfile, connectConnectionProfile, disconnectConnectionProfile, deleteConnectionProfile, createMetadataSet` | needs-review | Not promoted to canonical command entities. |
| Command inventory source path | `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md` | needs-review | Current generated target exists, but source is now archived and needs a new source home. |
| Old ApplicationShell frontend/backend roots | `ApplicationShell/frontend/** and ApplicationShell/backend/**` | not current proof | Preserved only as source material when present. |
