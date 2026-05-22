---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# IBM i Calcite Virtual DB Package Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec|IBM i Calcite Virtual DB Package Spec]].

## Requirements

- REQ-ibmi-package-reusable: The package is usable outside the workbench.
- REQ-ibmi-package-jt400: IBM i access goes through JT400.
- REQ-ibmi-package-calcite: Authored artifacts load into a Calcite schema/runtime.
- REQ-ibmi-package-avatica: Avatica is the v1 SQL/data interface.
- REQ-ibmi-package-relationship-metadata: Authored relationships are exposed through JDBC metadata where supported.
- REQ-ibmi-package-explicit-snapshot: Virtual database snapshot compilation is explicit and separate from saving working state.
- REQ-ibmi-package-visible-semantic-schemas: The normal JDBC surface exposes semantic schemas and SQL objects, not L1/L2 pipeline schema names.
- REQ-ibmi-package-saved-sql-view: A saved SQL query compiles as a SQL-visible view object.
- REQ-ibmi-package-no-avatica-ddl-authoring: Saved SQL views are not created through Avatica DDL.
- REQ-ibmi-package-name-collision-forbidden: Saved SQL views cannot replace or shadow existing SQL-visible objects.
- REQ-ibmi-package-sql-visible-l0-dtos: Public L0 DTOs expose SQL-visible relations, columns, access paths, dependencies, constraints, and diagnostics.
- REQ-ibmi-package-concise-connection-profile: User-facing connection profiles expose host, identity reference, credential mode, TLS flag, and default schema; JTOpen naming mode, library list, prompt, binary translation, and read-only flags are backend runtime policy unless a later spec explicitly adds a field.

## Acceptance Criteria

- AC-ibmi-package-no-workbench-imports: Package code does not import workbench UI modules.
- AC-ibmi-package-smoke-query: Avatica query path can execute a smoke query.
- AC-ibmi-package-invalid-mapping-issues: Invalid mappings produce `ValidationIssue` entries.
- AC-ibmi-package-fake-ibmi-adapter: Metadata fetch can run against a fake or test IBM i adapter.
- AC-ibmi-package-saved-view-after-snapshot: A saved SQL view appears in JDBC metadata only after explicit snapshot compilation and activation.
- AC-ibmi-package-no-l1-default-metadata: Normal Avatica metadata does not expose L1/internal augmentation objects.
- AC-ibmi-package-sql-visible-l0-import: A fake or fixture metadata import preserves SQL-visible relations, columns, source SQL type names, JDBC type codes, Calcite type names, access-path key tuples, dependencies, and formal SQL/Db2 constraints.
