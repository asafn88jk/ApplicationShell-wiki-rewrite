---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# IBM i Calcite Virtual DB Package Tests

Required test scenarios for [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec|IBM i Calcite Virtual DB Package Spec]].

- TEST-ibmi-virtual-database-validates: Virtual database validates without IBM i runtime.
- TEST-ibmi-invalid-mapping-issues: Invalid mappings produce `ValidationIssue`.
- TEST-ibmi-calcite-schema-columns: Calcite schema exposes authored tables and columns.
- TEST-ibmi-avatica-smoke-query: Avatica query path can execute a smoke query.
- TEST-ibmi-relationship-jdbc-metadata: Authored relationships are exposed through JDBC metadata where supported.
- TEST-ibmi-metadata-fetch-fake-adapter: Metadata fetch can run against a fake or test IBM i adapter.
- TEST-ibmi-vdb-explicit-snapshot: Saving working state does not change the active Avatica metadata until snapshot compilation and activation.
- TEST-ibmi-vdb-saved-sql-view: Saved SQL views compile as SQL-visible views in semantic schemas.
- TEST-ibmi-vdb-no-avatica-ddl-authoring: Saved SQL view creation does not call Avatica DDL.
- TEST-ibmi-vdb-name-collision: A saved SQL view that collides with any SQL-visible object is rejected.
- TEST-ibmi-sql-visible-l0-import: Metadata import preserves SQL-visible relations, columns, source SQL type names, JDBC type codes, Calcite type names, access-path key tuples, dependencies, and formal SQL/Db2 constraints.
- TEST-ibmi-l0-no-text-conversion-policy: L0 import results do not persist raw samples, decoded samples, sample-derived conclusions, CCSID cast settings, or bidi conversion settings.
- TEST-ibmi-text-ccsid-cast-record-level: Generated text mappings always trim source text, and `CAST(source_field AS VARCHAR(n) CCSID 424)` appears only when the owning record mapping enables CCSID cast.
- TEST-ibmi-text-bidi-independent-from-cast: Per-field bidi mapping is valid with or without owning record-level `ccsidCastEnabled: true`; generated SQL wraps either `TRIM(source_field)` or `TRIM(CAST(source_field AS VARCHAR(n) CCSID 424))` according to record policy.
- TEST-ibmi-jdbc-runtime-policy: Connection assembly sets disabled prompt, read-only access, binary translation policy, TLS flag, and profile default schema while keeping naming mode and library list out of the user-facing profile DTO.
- TEST-ibmi-contract-dialect-backed: IBM i package contracts use only validation keywords declared by the model contract dialect.
- TEST-ibmi-connection-import-scope-separated: Connection profile DTO owns the JDBC URL default schema; import scope DTO owns only import whitelists.
- TEST-ibmi-runtime-policy-not-user-profile: Prompt, read-only access, translate binary, secure flag, and database name live in runtime policy, not user-facing profile fields.
- TEST-ibmi-sql-visible-l0-dto: L0 import result DTO represents relations, columns, access paths, dependencies, formal SQL/Db2 constraints, and diagnostics.
- TEST-ibmi-l0-no-samples: L0 import result DTO rejects raw samples, decoded samples, sampled values, and sample-derived conclusions.
- TEST-ibmi-l0-column-type-facts: L0 column DTO validation requires source SQL type name, JDBC type code, Calcite type name, ordinal, and nullability.
- TEST-ibmi-working-vs-compiled-snapshot: Authored working state, compiled snapshot, and active snapshot ref are separate DTOs.
- TEST-ibmi-visible-schema-namespace: Generated semantic views and saved SQL views share one schema namespace and duplicate names are rejected.
- TEST-ibmi-runtime-state-outside-vdb-tree: Diagnostics, operation progress, health facts, and validation issues do not appear as `Virtual Databases` tree nodes.
