---
id: report.unresolved-semantic-conflicts
kind: report
owner: ApplicationShell
status: needs-review
proofStatus: needs-review
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/reports/unresolved-semantic-conflicts]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Unresolved Semantic Conflicts

## Carry-forward conflicts

- Historical authority snapshots had mutable contract-pack count mismatches. Active authority now points to implementation dashboards instead of copying counts.
- Legacy frontend-local command IDs remain implementation-linked UI actions but are not canonical `commands.ibmi.*` command entities.
- The command inventory generated target exists, but its historical source page was moved into the verbatim archive by this rewrite; a current source-home decision is still needed.
