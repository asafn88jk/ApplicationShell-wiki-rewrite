---
id: resource-leumitdb-ibmi-metadata-import-refresh-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/03-architecture/resources/l0/sql-visible-ontology.md
- ApplicationShell/LeumitDB/03-architecture/resources/l0/import-flow-algorithm.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/access-paths-key-tuples.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/**
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/**
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/**
implementationDeps: []
testingDeps: []
---

# IBM i Metadata Import Refresh Guide

## Purpose

Guide implementation of [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]] from local curated resources.

## Inputs

- [[ApplicationShell/LeumitDB/03-architecture/resources/l0/sql-visible-ontology]]
- [[ApplicationShell/LeumitDB/03-architecture/resources/l0/import-flow-algorithm]]
- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/access-paths-key-tuples]]
- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper]]

## Combined rule/model

```text
metadata set properties contain input LIB.FILE names
  -> import/refresh uses current user's active runtime connection
  -> classifier resolves object type through QSYS2/JDBC evidence
  -> global L0 objects are upserted once
  -> named sets store references to global objects
  -> virtual namespaces group references, not copies
  -> L1 works against the global metadata set
```

## Service wiring

```text
MetadataCatalogController or command handler
  -> CurrentUserService.requireUser()
  -> MetadataCatalogService.importSetInputs(user, setId)
  -> ActiveRuntimeConnectionRegistry.activeProfileName(user)
  -> IbmiConnectionProfileService.requireOwned(user, activeProfile)
  -> IbmiJdbcConnectionFactory.open(profile)
  -> MetadataCatalogRepository.inImportTransaction(...)
  -> L0MetadataImportService.importSqlName(...)
```

No metadata catalog class creates, edits, deletes, lists, or activates connection profiles.

## Import flow in implementation detail

```java
public ImportSetResult importSetInputs(CurrentUser user, String setId, List<MetadataSetInputDraft> drafts) {
    String activeProfile = activeRuntimeConnections.activeProfileName(user.username())
            .orElseThrow(() -> new MissingActiveRuntimeConnectionException(user.username()));
    IbmiConnectionProfile profile = profiles.requireOwned(user.username(), activeProfile);

    try (Connection connection = jdbcConnectionFactory.open(profile)) {
        return repository.inImportTransaction(() -> {
            metadataSetRepository.ensureGlobalSet();
            metadataSetInputRepository.replaceInputs(setId, drafts);
            ImportGeneration generation = repository.nextImportGeneration();
            ImportSetResult result = new ImportSetResult(setId, generation.value());

            for (MetadataSetInputSqlName input : metadataSetInputRepository.listBySet(setId)) {
                L0ImportResult one = l0ImportService.importSqlName(
                        connection,
                        input.sqlName(),
                        ImportContext.forSetInput(setId, input.id(), generation, input.options())
                );
                result.add(one);
            }
            return result;
        });
    }
}
```

Operation events wrap each step: active connection check, resolve, classify, import branch, persist, and summary.

## Branch table

| Branch | Resolver evidence | Exact behavior | Saved result |
|---|---|---|---|
| `BASE_RELATION` | DDS PF or SQL table | Upsert relation, replace columns, replace formal constraints, collect access paths, add global+named membership | `L0Relation(BASE)` |
| `DERIVED_RELATION` | DDS LF/JLF or SQL view | Upsert relation, replace columns, load dependencies, recursively import base targets with visited guard, add memberships | `L0Relation(DERIVED)` + dependency edges |
| `ACCESS_PATH_PROVIDER` | SQL index/IX-like provider with base/key evidence | Resolve base, import/update base, collect provider tuple, attach path to base, point input/member to base + access path | `L0AccessPath` under base table |
| `NON_IMPORTABLE` | not found, source file, ambiguous/unsupported | Persist input status and diagnostic; do not create relation object | `L0Diagnostic` |

## PF/LF/JLF/IX/table/view handling

| Input source | Classifier result | Related entity behavior | Access path behavior |
|---|---|---|---|
| DDS PF | `BASE_RELATION` | none required | collect SQL indexes and DDS access-path evidence exposed for the PF |
| SQL table | `BASE_RELATION` | import formal FK parent/child targets only if explicitly requested later; current import stores constraints on the table | collect SQL indexes from `SYSINDEXES/SYSKEYS` |
| DDS non-join LF | `DERIVED_RELATION` | recursively import its one base PF/table | attach LF tuple to base only if all key columns map to one base; otherwise diagnostic |
| DDS join LF | `DERIVED_RELATION` | recursively import every base PF/table | do not attach tuple to a single base; diagnostic if keys are present but multi-base |
| DDS IX | `ACCESS_PATH_PROVIDER` only when base+keys are observable | recursively import base PF/table | attach tuple to base; otherwise `DDS_IX_UNSUPPORTED` |
| SQL index | `ACCESS_PATH_PROVIDER` | recursively import base SQL table/PF | attach `SYSKEYS` tuple to base |
| SQL view | `DERIVED_RELATION` | recursively import `SYSVIEWDEP` targets when exposed | no access path on the view itself |

## Access path/key tuple implementation

```java
record AccessPathDraft(
        SqlName baseRelation,
        SqlName providerName,
        ProviderKind providerKind,
        boolean uniqueTuple,
        boolean usable,
        List<KeyPartDraft> keyParts,
        List<DiagnosticDraft> diagnostics
) {}

record KeyPartDraft(
        int ordinalPosition,
        @Nullable String columnName,
        @Nullable String systemColumnName,
        SortDirection ordering,
        @Nullable String keyExpression,
        boolean expressionKey,
        boolean usableForColumnPredicate
) {}
```

Algorithm:

1. Sort key rows by ordinal position.
2. Create one key part per row.
3. If any leading key part lacks a column name or is expression-only, mark the corresponding prefix unusable.
4. Build usable prefixes from contiguous leftmost key parts that are usable for column predicates.
5. Set `uniqueTuple = true` only from provider uniqueness evidence; never infer single-column uniqueness from multi-column tuples.
6. Persist provider diagnostics for sparse/filter/EVI/unknown cases.

Prefix example:

```text
Tuple: UNIQUE(A ASC, B DESC, C ASC)
Usable prefixes: (A), (A,B), (A,B,C)
Not usable: (B), (C), (B,C)
Column uniqueness: none for A/B/C because tuple length is 3
```

## Refresh flow

Refresh reuses the import flow with an existing set/input selection or selected global relation stable keys.

Rules:

- Use only the current user's active runtime connection.
- Re-resolve every input SQL name; do not treat stale `l0_relation` rows as complete.
- Upsert global objects by stable key.
- Replace fully observed children: columns, formal constraints, view dependencies.
- Mark no-longer-observed access paths as stale or inactive for the current generation before hiding/removing them.
- Keep missing inputs with diagnostics so the set editor can show what failed.

## Diagnostics contract

| Code | Severity | Required message content |
|---|---|---|
| `MISSING_ACTIVE_RUNTIME_CONNECTION` | `ERROR` | current user, operation name; no passwords |
| `TARGET_NOT_FOUND` | `WARN` | requested `LIB.FILE` |
| `TARGET_AMBIGUOUS` | `WARN` | requested name and conflicting evidence names |
| `NON_IMPORTABLE_SOURCE_FILE` | `WARN` | requested name and source object type |
| `DDS_IX_UNSUPPORTED` | `WARN` | requested IX and missing evidence category |
| `ACCESS_PATH_KEYS_MISSING` | `WARN` | provider name and base name if known |
| `JLF_ACCESS_PATH_NOT_ATTACHED` | `INFO` | JLF name and base count |
| `VIEW_DEPENDENCY_UNAVAILABLE` | `INFO` | view name and fallback status |
| `FORMAL_CONSTRAINT_INCOMPLETE` | `WARN` | constraint name and missing key/ref side |
| `IMPORT_RECURSION_GUARD` | `INFO` | stable key already visited |

## Repository write order

```text
for each import result:
  1. ensure global set
  2. upsert input row
  3. upsert relation row when branch creates relation
  4. replace relation children
  5. upsert access paths/key parts
  6. upsert dependencies/constraints
  7. insert diagnostics
  8. ensure global membership
  9. ensure named set relation/access-path membership
 10. update input last_status and target pointers
```

## Testing notes

- Use fixture JSON rows for classifier/service unit tests without mocks of the branch table.
- Use a real IBM i fixture library for no-mock E2E checks.
- Verify duplicate named set additions share the same relation id.
- Verify direct IX input results in an input pointer to base relation plus access path, not an IX relation.
- Verify operation logs do not contain `password`, encrypted password values, JDBC URLs with credentials, or authorization headers.

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
