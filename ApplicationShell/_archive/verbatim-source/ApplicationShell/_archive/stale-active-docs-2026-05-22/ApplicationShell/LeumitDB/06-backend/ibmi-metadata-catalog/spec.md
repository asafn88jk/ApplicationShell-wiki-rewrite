---
id: leumitdb-ibmi-metadata-catalog
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
- ApplicationShell/LeumitDB/03-architecture/resources/l0/sql-visible-ontology.md
- ApplicationShell/LeumitDB/03-architecture/resources/l0/import-flow-algorithm.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/access-paths-key-tuples.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper.md
- ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/qsys2-catalog-service.md
- ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/l0-catalog-service.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md
testingDeps:
- reachable IBM i test server/profile available for no-mock checks
- fixture library loaded with PF, LF, JLF, IX, SQL table, and SQL view objects
- metadata catalog repository implemented
- operation logging implemented
---

# IBM i Metadata Catalog

Backend stores the global metadata set, named metadata sets, virtual schema namespaces, and SQL-visible L0 facts imported from IBM i metadata.

This is a cold execution packet for `com.leumitdb.catalog/**` and `com.leumitdb.catalog.l0/**` under `ApplicationShell/backend`.

## User model to preserve

- Metadata set inputs are `LIB.FILE` SQL names supplied as catalog set properties in editor/inspector surfaces. They are not explorer tree nodes.
- Input SQL names can identify DDS PFs, DDS LFs, DDS join LFs, DDS IX objects, SQL tables, or SQL views.
- Import resolves related entities according to the classified source type. After import, saved displayable objects are treated as tables/views: `L0Relation(BASE)` or `L0Relation(DERIVED)`.
- Access paths are ordered key tuples relevant to base tables. An IX/index/LF key is never a standalone query target in L0.
- There is one global metadata set. Every imported relation and usable access path fact is stored globally.
- Named metadata sets organize references to global objects, not copies. The same object in multiple named sets is the same persisted object.
- L1 authoring and validation read from the global metadata set.
- Metadata sets can define one-level virtual schema namespaces/containers. These are UI organization and graph projection as `Area(schema)`, not nested database schemas.
- Metadata Catalog uses the active runtime connection only for `IMPORT` and `REFRESH`. It is not a connection manager and does not store or select IBM i passwords.

## Purpose

Define backend import, refresh, storage, classification, SQL-visible L0 facts, type mapping, diagnostics, fixtures, and no-mock checks for the LeumitDB IBM i metadata catalog.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted catalog sets, input SQL names, virtual namespaces, global relation objects, columns, access paths, constraints, dependencies, diagnostics, and membership references.
- Operation state owns in-flight import/refresh progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/frontend-api]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md|ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]

## UI behavior

- Backend behavior is surfaced through command results, validation issues, operation events, and query responses.
- Backend code does not directly render UI.
- UI receives disabled states, errors, refresh hints, and result routing through contracts.
- Input SQL names are rendered as editable properties of a metadata set, not nodes in the catalog graph.
- Virtual schema namespaces are one-level containers only. They may group references in set editors and may project as `Area(schema)` in semantic graph output.

## Failure behavior

- Validation failure returns structured issues and does not save partial changes.
- Unavailable active runtime connection returns a typed error and operation log entry.
- QSYS2/JDBC ambiguity records `L0Diagnostic` rows and keeps the import result deterministic.
- Unexpected exceptions return a safe user message plus diagnostic log line without IBM i passwords, encrypted values, or LeumitDB password hashes.

## Persistence schema and repositories

Implementation uses Spring repositories under `com.leumitdb.catalog` and `com.leumitdb.catalog.l0`. The concrete DDL, repository interfaces, transaction boundaries, and invariants are specified in [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories.md|schema-and-repositories]].

Required persisted groups:

| Group | Tables | Repository boundary |
|---|---|---|
| Global metadata objects | `l0_relation`, `l0_column`, `l0_access_path`, `l0_access_path_key_part`, `l0_constraint`, `l0_constraint_key_part`, `l0_relation_dependency`, `l0_diagnostic` | `L0RelationRepository`, `L0ColumnRepository`, `L0AccessPathRepository`, `L0ConstraintRepository`, `L0DependencyRepository`, `L0DiagnosticRepository` |
| Global and named sets | `metadata_set`, `metadata_set_member_reference` | `MetadataSetRepository`, `MetadataSetMembershipRepository` |
| Input SQL names | `metadata_set_input_sql_name` | `MetadataSetInputRepository` |
| Virtual schema namespaces | `metadata_virtual_schema_namespace` | `VirtualSchemaNamespaceRepository` |
| Import transaction orchestration | all above | `MetadataCatalogRepository` or `MetadataImportUnitOfWork` |

Persistence invariants:

- The singleton global set has `set_kind = 'GLOBAL'` and fixed logical name `GLOBAL`.
- `l0_relation.stable_key = 'RELATION:' || upper(sql_schema) || '.' || upper(sql_name)` is unique.
- Named set membership references `l0_relation.id` and may optionally reference `l0_access_path.id` when an input was an IX/index/access-path provider.
- Named set membership must not duplicate relation/column/access-path rows.
- Virtual namespaces are unique per set and have no parent namespace field.
- Deleting a named set deletes only its inputs, namespace rows, and membership references. It does not delete global L0 objects.

## Runtime import/refresh boundary

```text
current LeumitDB user
  -> ActiveRuntimeConnectionRegistry.activeProfileName(user)
  -> IbmiConnectionProfileService.requireOwned(user, profileName)
  -> IbmiJdbcConnectionFactory.open(profile)
  -> Qsys2MetadataClient / JDBC DatabaseMetaData discovery
  -> MetadataImportUnitOfWork persists global objects and set references
```

Rules:

- `connect`/`test` live in IBM i connection profiles. They do not import metadata.
- `IMPORT` and `REFRESH` fail fast if no active runtime connection exists for the current user.
- Metadata Catalog does not list, create, update, delete, or activate connection profiles.
- Operation logs identify the active profile name and target SQL names but never IBM i passwords.

## Metadata set behavior

### Global metadata set

The global metadata set contains every imported relation and access-path fact added through Metadata Catalog.

L1 authoring, Calcite model compilation, graph projection, and validation read global L0 objects. Named sets are filters/organizers over that global store.

### Named metadata sets

A named metadata set stores:

- input SQL names with options and last result pointers;
- membership references to imported global objects;
- optional one-level virtual schema namespaces for UI/graph grouping.

Named sets do not hold copies. If the same SQL object is added to more than one set, it is the same `l0_relation` row.

### Input SQL names

Input SQL names are persisted as set properties:

```text
metadata_set_input_sql_name
  set_id
  ordinal_position
  sql_schema
  sql_name
  include_related_access_paths
  include_related_derived_relations
  last_status
  last_target_relation_id
  last_target_access_path_id
```

They are not `L0Relation` objects and are not tree nodes.

### Virtual schema namespaces

A virtual namespace is one level deep and belongs to one metadata set:

```text
metadata_virtual_schema_namespace
  set_id
  namespace_name
  label
```

Projection rule: each namespace projects as `Area(namespace_name)`. Members without a namespace project under the real SQL schema area or a default `Area(Unassigned)` depending on the caller view.

## Import/refresh algorithm

High-level flow:

```text
importOrRefresh(setId, inputSqlNames)
  require active runtime connection for current user
  open read-only discovery connection
  upsert input SQL names as set properties
  for each input in ordinal order:
    importSqlName(input.sqlName, ImportOptions, VisitSet.empty)
    update input.last_* result pointers and diagnostics
  commit global object upserts and set membership references in one unit of work
  emit operation progress/log events
```

Stable identity:

- Relation identity key: uppercase SQL schema/name after QSYS2 resolution, not display label.
- Access path identity key: base relation id + provider SQL or system schema/name + provider kind.
- Visit set key: classifier branch + resolved SQL schema/name + system schema/name when present.

### Classifier branch table

| Requested SQL name resolves to | Primary evidence | Branch | Related import behavior | Saved display result |
|---|---|---|---|---|
| DDS PF | `SYSFILES.NATIVE_TYPE = PHYSICAL` and not `SQL_OBJECT_TYPE = INDEX/VIEW`; cross-check `SYSTABLES` if present | `BASE_RELATION` | Import relation, columns, formal constraints if any, and related SQL/DDS access paths when evidence is sufficient | `L0Relation(BASE)` |
| SQL table | `SYSFILES.SQL_OBJECT_TYPE = TABLE` or `SYSTABLES.TABLE_TYPE` table-like | `BASE_RELATION` | Import relation, columns, formal constraints, SQL indexes/access paths | `L0Relation(BASE)` |
| DDS LF over one PF | `SYSFILES.NATIVE_TYPE = LOGICAL`, based-on file count `1`, selectable columns visible | `DERIVED_RELATION` | Import LF as derived relation; recursively import the base PF; attach a key tuple to the base only when all key columns map to one base relation | `L0Relation(DERIVED)` plus dependency |
| DDS join LF | `SYSFILES.NATIVE_TYPE = LOGICAL`, based-on file count `> 1` or dependency evidence has multiple bases | `DERIVED_RELATION` | Import JLF as derived relation; recursively import every base; do not attach its key tuple to a single base relation | `L0Relation(DERIVED)` plus dependencies |
| SQL view | `SYSFILES.SQL_OBJECT_TYPE = VIEW` or `SYSTABLES.TABLE_TYPE` view-like | `DERIVED_RELATION` | Import view columns; import `SYSVIEWDEP` targets when available; recursively import table/view bases with visited guard | `L0Relation(DERIVED)` plus dependencies |
| SQL index | `SYSFILES.SQL_OBJECT_TYPE = INDEX` or `SYSINDEXES` row by index schema/name | `ACCESS_PATH_PROVIDER` | Resolve base relation, import/update base, collect ordered key tuple from `SYSKEYS`, attach access path to base | `L0AccessPath` on base; optional set member pointer to access path |
| DDS IX/access-path object | `SYSFILES` classifies as logical/index-like and QSYS2/JDBC exposes one base table plus key evidence | `ACCESS_PATH_PROVIDER` if base and keys are resolvable, else `NON_IMPORTABLE` diagnostic | Resolve/import base and attach tuple when evidence is complete; otherwise record unsupported/ambiguous diagnostic | `L0AccessPath` on base or diagnostic |
| Anything else | not found, source member, program object, ambiguous rows | `NON_IMPORTABLE` | No global relation copy; persist input diagnostic | `L0Diagnostic` |

### Branch implementation details

| Branch | Required method sequence | Persistence writes |
|---|---|---|
| `BASE_RELATION` | `resolveTarget` -> `loadColumns` -> `loadConstraints` -> `collectAccessPathsForBase` | Upsert `l0_relation(BASE)`, replace columns for relation, replace formal constraints, upsert access paths/key parts, add global and named-set member references |
| `DERIVED_RELATION` | `resolveTarget` -> `loadColumns` -> `loadDependencies` -> recursively import dependencies | Upsert `l0_relation(DERIVED)`, replace columns, replace dependency edges, add global/named-set member references, import bases with visited guard |
| `ACCESS_PATH_PROVIDER` | `resolveProviderBase` -> recursively import base as `BASE_RELATION` -> `collectDirectProvider` | Upsert base relation if needed, upsert `l0_access_path` and `l0_access_path_key_part`, point input and named-set member to base relation plus access path |
| `NON_IMPORTABLE` | `resolveTarget` -> `diagnostic` | Upsert input row, insert diagnostic tied to input; no relation row |

### Refresh semantics

- Refresh re-runs discovery for existing input SQL names and/or selected existing relations through the current user's active runtime connection.
- Refresh updates global rows in place by stable key.
- Refresh must mark missing objects with diagnostics and `last_status = MISSING` without deleting named set input rows.
- Refresh may mark stale access paths/dependencies inactive for the refreshed relation when they are no longer observed in the current generation.
- Refresh never switches connection profiles or opens credentials outside the active profile path.

## Access path and key tuple rules

Access paths are ordered tuples attached to base tables.

| Rule | Implementation detail |
|---|---|
| Tuple identity | `l0_access_path` is identified by base relation + provider name + provider kind. |
| Key parts | Store one `l0_access_path_key_part` per ordered key component with ordinal, column name if known, ordering, expression text if present, and `usable_for_column_predicate`. |
| Prefixes | Usable prefixes are leftmost prefixes only: `(A)`, `(A,B)`, `(A,B,C)` for tuple `(A,B,C)`. `(B)` or `(B,C)` are not prefixes. |
| Uniqueness | `unique = true` is tuple-level. Do not mark `A` unique for `UNIQUE(A,B)` unless the tuple length is one. |
| Expressions | Expression key parts remain in the tuple but are not column predicate prefixes unless the source exposes an unambiguous column name. |
| Views/JLFs | Do not attach an access path to a view or a multi-base JLF. If an LF over one base exposes complete key evidence, attach that provider's tuple to the base relation and retain dependency/view metadata on the LF relation. |
| SQL index rows | `SYSINDEXES` + `SYSKEYS` are authoritative for SQL-created indexes. `IS_UNIQUE` values representing unique indexes map to tuple-level `unique = true`; encoded vector or sparse/special index details should add diagnostics when they reduce usability. |
| DDS keys | DDS PF/LF keys can become `L0AccessPath` only when QSYS2/JDBC exposes provider, base, and ordered key columns. Missing evidence is a diagnostic, not DTO pollution. |
| Constraints | Access paths, DDS keys, LF keys, index names, and name similarity do not create FK relationships. Formal PK/unique/FK constraints come only from Db2 catalog constraints. |

## QSYS2/JDBC discovery resource map

Each leaf resource below has exactly one primary source/reference and contains adapted implementation guidance, not verbatim dumps.

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view.md|SYSFILES view]] | Broad object resolution: PF/LF/JLF/IX/table/view source shape and system names |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view.md|SYSTABLES view]] | Table/view cross-check and SQL table/view fallback |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view.md|SYSCOLUMNS view]] | SQL-visible column names, order, type metadata |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view.md|SYSINDEXES view]] | SQL index provider rows and base relation pointer |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view.md|SYSKEYS view]] | Ordered SQL index key tuple parts |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view.md|SYSCST view]] | Formal constraint headers |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view.md|SYSKEYCST view]] | Ordered formal constraint key columns |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view.md|SYSREFCST view]] | FK referenced unique/PK constraint targets and actions |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view.md|SYSVIEWDEP catalog entry]] | View dependency target lookup where available |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata.md|JDBC DatabaseMetaData]] | Driver fallback for tables, columns, indexes, and imported keys when QSYS2 evidence is release-dependent |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets.md|Discovery snippets]] | Query sequence and target `Qsys2MetadataClient` methods |

## Initial IBM i to Calcite type mapping

| JDBC/source type | Calcite-facing type | Notes |
|---|---|---|
| `CHAR` | `CHAR` | preserve length |
| `VARCHAR`, `LONGVARCHAR` | `VARCHAR` | preserve length |
| `CLOB`, `DBCLOB`, `NCLOB` | `VARCHAR` | mark `largeObject = true` |
| `BINARY` | `BINARY` | preserve length |
| `VARBINARY`, `LONGVARBINARY` | `VARBINARY` | preserve length |
| `BLOB` | `VARBINARY` | mark `largeObject = true` |
| `DECIMAL`, `NUMERIC` | `DECIMAL` | preserve precision/scale |
| `SMALLINT`, `INTEGER`, `BIGINT` | same Calcite type | numeric scalar |
| `REAL`, `FLOAT` | `REAL` | initial policy |
| `DOUBLE` | `DOUBLE` | initial policy |
| `DATE`, `TIME`, `TIMESTAMP` | same Calcite type | include timezone timestamp JDBC codes as timestamp initially |
| `BOOLEAN`, `BIT` | `BOOLEAN` | initial policy |
| `XML` | `VARCHAR` | preserve `sourceSqlTypeName = XML`, mark large/special |
| `DECFLOAT` | `DOUBLE` initially | final exact policy remains a backend decision; emit caveat diagnostic |
| `ROWID` | `VARBINARY` initially | final exact policy remains a backend decision; emit caveat diagnostic |
| unknown | `ANY` | emit diagnostic |

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataCatalogController.java` | API/command-facing metadata set/import endpoints | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataCatalogService.java` | set/input/namespace orchestration and active connection checks | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataCatalogRepository.java` | transaction boundary over set and L0 repositories | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataSetRepository.java` | global/named set CRUD | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataSetInputRepository.java` | input SQL name properties | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/MetadataSetMembershipRepository.java` | named set/global references to L0 objects | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/VirtualSchemaNamespaceRepository.java` | one-level namespace containers | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0MetadataImportService.java` | import/refresh branch orchestration and recursion guard | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0RelationClassifier.java` | classify target SQL name | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java` | QSYS2/JDBC query methods | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0AccessPathCollector.java` | provider-to-key-tuple collection | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/CalciteTypeMapper.java` | JDBC/source SQL type to Calcite-facing type | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0RelationRepository.java` | persisted relation boundary | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0ColumnRepository.java` | persisted column boundary | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0AccessPathRepository.java` | persisted access path/key part boundary | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0ConstraintRepository.java` | formal constraint boundary | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0DependencyRepository.java` | derived/base dependency boundary | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0DiagnosticRepository.java` | import diagnostic boundary | planned |

## Fixture pack

Fixture requirements and expected outcomes are specified in [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md|l0-import-fixture-pack]] with machine-readable expected rows in [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-fixture-expected-results.json|l0-fixture-expected-results]].

Minimum fixture objects:

| Fixture object | Source kind | Expected branch |
|---|---|---|
| `LDBFIX.CUSTPF` | DDS physical file | `BASE_RELATION` |
| `LDBFIX.CUSTCITY` | DDS non-join logical file over `CUSTPF` | `DERIVED_RELATION` with one base |
| `LDBFIX.ORDCUSTJ` | DDS join logical file over `ORDPF` and `CUSTPF` | `DERIVED_RELATION` with multiple bases |
| `LDBFIX.CUSTIX1` | DDS IX/access-path provider over `CUSTPF` | `ACCESS_PATH_PROVIDER` when base/key evidence is available; diagnostic otherwise |
| `LDBFIX.SQL_CUSTOMER` | SQL table with CLOB/DECFLOAT/BOOLEAN coverage | `BASE_RELATION` |
| `LDBFIX.ACTIVE_CUSTOMER_VIEW` | SQL view over `SQL_CUSTOMER` | `DERIVED_RELATION` |

## Checks

No-mock and fixture-backed checks are specified in [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/checks/no-mock-and-fixture-checks.md|no-mock-and-fixture-checks]].

Required check groups:

| Check | Type | Requires |
|---|---|---|
| classify/import PF, LF, JLF, IX, SQL table, SQL view | fixture-backed integration | fixture pack rows or loaded IBM i fixture library |
| duplicate add across named sets references same global relation | repository integration | implemented persistence schema |
| input SQL names remain set properties, not nodes | repository/API integration | metadata set DTO/API implementation |
| virtual namespace projects as one-level `Area(schema)` | semantic projection check | namespace repository + graph projection |
| direct IX import resolves base relation + access path pointer | no-mock IBM i or full fixture | active connection + fixture IX |
| no password leak in logs/diagnostics/results | E2E | operation logging + active profile |
| refresh uses active runtime connection only | E2E | active profile registry + fixture server |
| access path prefix and uniqueness rules | fixture-backed unit/integration | expected results JSON |
| formal FK comes only from `SYSCST`/`SYSKEYCST`/`SYSREFCST` | fixture-backed integration | SQL FK fixture |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/LeumitDB/03-architecture/resources/l0/import-flow-algorithm]] | branch algorithm and special cases | curated |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories]] | DDL and repository methods | execution packet |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets]] | SQL query and JDBC discovery sequence | execution packet |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide]] | import/refresh implementation guide | execution packet |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack]] | fixture objects and expected branch outcomes | execution packet |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/checks/no-mock-and-fixture-checks]] | verification gates | execution packet |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service]] | import service skeleton | curated |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier]] | classifier skeleton | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector]] | access path collector skeleton | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper]] | initial type mapper code | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/qsys2-catalog-service]] | current limited QSYS2 seam to replace/extend | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/dds-sql-type-mapper]] | old DDS-only mapping to avoid carrying forward as public model | curated |

## Related specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Code shapes

```java
public enum ClassifiedRelationKind {
    BASE_RELATION,
    DERIVED_RELATION,
    ACCESS_PATH_PROVIDER,
    NON_IMPORTABLE
}

public record L0ImportRequest(
        SqlName targetSqlName,
        String metadataSetId,
        boolean includeRelatedAccessPaths,
        boolean includeRelatedDerivedRelations
) {}

public record SqlName(String schema, String name) {
    public SqlName {
        schema = requireIdentifier(schema).toUpperCase(Locale.ROOT);
        name = requireIdentifier(name).toUpperCase(Locale.ROOT);
    }
}
```

```java
public interface Qsys2MetadataClient {
    Optional<ResolvedSqlObject> resolve(SqlName name, Connection connection) throws SQLException;
    List<ColumnRow> columns(SqlName relationName, Connection connection) throws SQLException;
    List<IndexRow> sqlIndexesForBase(SqlName baseRelation, Connection connection) throws SQLException;
    Optional<IndexRow> sqlIndexByName(SqlName indexName, Connection connection) throws SQLException;
    List<KeyRow> indexKeys(SqlName indexName, Connection connection) throws SQLException;
    List<ConstraintRow> constraints(SqlName relationName, Connection connection) throws SQLException;
    List<ConstraintKeyRow> constraintKeys(SqlName relationName, Connection connection) throws SQLException;
    Optional<RefConstraintRow> refConstraint(SqlName constraintName, Connection connection) throws SQLException;
    List<DependencyRow> viewDependencies(SqlName derivedRelation, Connection connection) throws SQLException;
    JdbcFallbackMetadata jdbcFallback(Connection connection);
}
```

## Open decisions

- Final exact policies for `XML`, `DECFLOAT`, and `ROWID` Calcite mapping remain open; current packet requires explicit diagnostics for these caveat mappings.
- DDS IX key tuple import is accepted only when target IBM i release/JDBC driver exposes enough base/key evidence. Otherwise the fixture expects a deterministic diagnostic rather than a fake relation.
- Whether `includeRelatedDerivedRelations` is enabled in the first Metadata Catalog UI remains open, but backend import options must support it.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-107`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-01 — Identity and bounded scope | satisfied | See `IR-01` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |
| IR-15 — Evidence chain | satisfied | See `IR-15` subsection below or the explicit packet evidence path. |
| mandatory review | satisfied | Reviewed against IR-SPEC-01 through IR-SPEC-15; unsupported readiness claims are not introduced. |

### IR-SPEC-01 identity and bounded scope

- Frontmatter identity is retained.
- Bounded scope is this note plus the packet task row above.
- In scope: close the listed IR-SPEC gaps for this note.
- Out of scope: product implementation code, broad product readiness claims, and unmanifested edits.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-107-001: IBM i Metadata Catalog has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-107-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-107-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-107-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md` plus row `IRT-107` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-107`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/frontend-api` | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]]; source spec [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/state-and-events` | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]; source spec [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]] | requirements input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/schemas/FrontendApiError.schema.json]] | schema input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/api/openapi.yaml]] | OpenAPI input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/examples/frontend-api-smoke-sequence.yaml]] | fixture/example input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/executable-checks]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/frontend-api-contract-test-notes]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/gap-closure-tests]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/requirements]] | requirements input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-dialog-action.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-log-entry.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-event.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-request.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-state.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-progress.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/commands/operation-overlay-commands.yaml]] | command catalog input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/invalid-operation-overlay-event-password-log.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-import-started.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-progress.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/contract-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/executable-checks]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/gap-closure-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/requirements]] | requirements input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/primary-selection.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/product-event.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/query-key.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/invalid-product-event-password.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-product-event.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-query-key.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/contract-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/executable-checks]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/gap-closure-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-107-001 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-107-009 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
