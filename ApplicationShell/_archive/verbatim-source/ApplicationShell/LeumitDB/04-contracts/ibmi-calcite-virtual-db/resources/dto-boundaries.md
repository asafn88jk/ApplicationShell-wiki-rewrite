---
id: package.ibmi-calcite-virtual-db.resource.dto-boundaries
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - platform.contract-kernel.resource.model-contract-dialect
  - package.ibmi-calcite-virtual-db.resource.jtopen-source-context
  - package.ibmi-calcite-virtual-db.resource.calcite-virtual-db-model
---

# DTO Boundaries

The IBM i Calcite virtual database package uses separate DTO families. Implementers must not merge these families to reduce file count.

## DTO Families

| Family | Owns | Does not own |
|---|---|---|
| `ConnectionProfile` | user-facing host, identity reference, credential mode, TLS flag, default schema used in the JDBC URL path | username/password values, JDBC naming mode, library list, prompt, access, translate binary, pool settings, timeout settings, CCSID, bidi settings |
| `ImportScope` | explicit metadata import whitelist | credentials, default schema, runtime JDBC policy, virtual database schema namespace |
| `JdbcRuntimePolicy` | backend-owned prompt/access/translate-binary/secure URL assembly facts using the profile default schema | user-editable connection profile fields |
| `L0ImportResult` | immutable SQL-visible L0 import result from QSYS2/JDBC metadata | raw samples, decoded samples, sample-derived conclusions, authored semantic names, PF/LF/IX public object DTOs |
| `AuthoredVirtualDatabase` | editable semantic schemas, generated object mappings, saved SQL views, relationship overlays, active snapshot ref | runtime health, connection profile tree, jobs, diagnostics |
| `VirtualDatabaseSnapshot` | immutable compiled Calcite/Avatica SQL surface | working-state mutations, import jobs, diagnostics tree |
| `ActiveSnapshotRef` | explicit pointer from virtual database id to active compiled snapshot id | lifecycle workflow |
| `DiagnosticFact` | exact bounded diagnostic identity for panels and exports | primary UI stack traces |
| `OperationProgress` | metadata import, validation, compile, and preview progress | object navigation hierarchy |
| `HealthFact` | sidecar, Avatica, Calcite schema load, connection check health | virtual database tree nodes |
| `ValidationIssue` | deterministic contract/domain validation failures | implementation exceptions as UI content |

## Source Scope Rule

Connection profile and import scope are separate DTOs. The profile stores how to reach an IBM i host, including the default schema used in `jdbc:as400://system-name/default-schema`. The import scope stores SQL-visible import targets for that host.

`ImportScope` requires:

- `importScopeId`
- `connectionProfileId`
- `includeLibraries`
- `includeFiles`

`includeLibraries` and `includeFiles` are whitelists. Broad catalog import is forbidden in v1.

## L0 Import Rule

Public L0 uses SQL-visible relation DTOs:

- `L0Relation`
- `L0Column`
- `L0AccessPath`
- `L0RelationDependency`
- `L0Constraint`
- `L0Diagnostic`

QSYS2/JDBC metadata supplies public L0 relation and column shape. QDBRTVFD and JT400 may support importer diagnostics or later enrichment, but they do not define public L0 schema fields.

## Snapshot Rule

There are no multi-stage lifecycle states.

Working state changes through explicit commands. A compiled `VirtualDatabaseSnapshot` is created only by an explicit compile command. `ActiveSnapshotRef` changes only by an explicit activate snapshot command.

## Runtime State Rule

Runtime state does not appear under the `Virtual Databases` tree. Diagnostics, operations, jobs, sidecar health, Avatica health, and connection profile status are panel/status data.
