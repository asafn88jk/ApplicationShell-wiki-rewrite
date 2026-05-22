---
id: resource-leumitdb-ibmi-metadata-persistence-schema-repositories
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourcePath: ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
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

# Metadata Catalog Persistence Schema And Repositories

## Purpose

Define concrete persistence tables, transaction boundaries, and repository method shapes for [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]].

The schema is relational and Spring-JDBC-friendly. It uses text UUIDs in the spec so implementers can map to H2/PostgreSQL/native UUID without changing behavior.

## What to keep

- The relational schema below is the target persistence shape for implementation.
- Named sets store references to global L0 objects, not copies.
- Input SQL names remain set properties.
- Virtual namespaces are one-level UI grouping containers.

## Invariants

- There is one singleton global metadata set: `metadata_set.set_kind = 'GLOBAL'`, `metadata_set.name = 'GLOBAL'`.
- All imported relations and access-path facts live globally in L0 tables.
- Named sets contain input SQL names and membership references. They never copy columns, constraints, or access paths.
- Input SQL names are set properties, not graph/tree nodes.
- Virtual schema namespaces are one level deep and set-scoped. There is no `parent_namespace_id`.
- Relation stable keys are uppercase SQL schema/name after catalog resolution.
- Access path stable keys are base relation + provider name + provider kind.
- Repository save methods that replace child rows must run in one transaction per import/refresh unit.

## DDL packet

```sql
create table metadata_set (
    id varchar(36) primary key,
    set_kind varchar(16) not null check (set_kind in ('GLOBAL', 'NAMED')),
    name varchar(128) not null,
    display_name varchar(256) not null,
    description varchar(2000),
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (set_kind, name),
    check ((set_kind = 'GLOBAL' and name = 'GLOBAL') or set_kind = 'NAMED')
);

create table l0_relation (
    id varchar(36) primary key,
    stable_key varchar(320) not null unique,
    sql_schema varchar(128) not null,
    sql_name varchar(128) not null,
    system_schema varchar(10),
    system_name varchar(10),
    relation_kind varchar(16) not null check (relation_kind in ('BASE', 'DERIVED')),
    source_kind varchar(32) not null check (source_kind in ('DDS_PF', 'DDS_LF', 'DDS_JLF', 'SQL_TABLE', 'SQL_VIEW', 'UNKNOWN')),
    source_native_type varchar(64),
    source_sql_object_type varchar(64),
    source_table_type varchar(64),
    import_status varchar(32) not null check (import_status in ('ACTIVE', 'MISSING', 'AMBIGUOUS', 'ERROR')),
    last_imported_at timestamp not null,
    last_observed_at timestamp not null,
    import_generation bigint not null,
    source_fingerprint varchar(128),
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (sql_schema, sql_name)
);

create table l0_column (
    id varchar(36) primary key,
    relation_id varchar(36) not null references l0_relation(id) on delete cascade,
    ordinal_position integer not null,
    column_name varchar(128) not null,
    system_column_name varchar(10),
    source_sql_type_name varchar(64) not null,
    jdbc_type integer,
    calcite_type_name varchar(64) not null,
    length integer,
    numeric_precision integer,
    numeric_scale integer,
    nullable boolean not null,
    large_object boolean not null default false,
    special_type boolean not null default false,
    hidden boolean not null default false,
    column_expression text,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (relation_id, ordinal_position),
    unique (relation_id, column_name)
);

create table l0_access_path (
    id varchar(36) primary key,
    stable_key varchar(512) not null unique,
    base_relation_id varchar(36) not null references l0_relation(id) on delete cascade,
    provider_sql_schema varchar(128) not null,
    provider_sql_name varchar(128) not null,
    provider_system_schema varchar(10),
    provider_system_name varchar(10),
    provider_kind varchar(32) not null check (provider_kind in ('DDS_LF', 'DDS_IX', 'SQL_INDEX', 'JDBC_INDEX', 'UNKNOWN')),
    unique_tuple boolean not null,
    usable boolean not null,
    sparse_or_filtered boolean not null default false,
    encoded_vector boolean not null default false,
    diagnostic_code varchar(128),
    last_imported_at timestamp not null,
    import_generation bigint not null,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (base_relation_id, provider_sql_schema, provider_sql_name, provider_kind)
);

create table l0_access_path_key_part (
    id varchar(36) primary key,
    access_path_id varchar(36) not null references l0_access_path(id) on delete cascade,
    ordinal_position integer not null,
    column_name varchar(128),
    system_column_name varchar(10),
    ordering varchar(8) check (ordering in ('ASC', 'DESC', 'UNKNOWN')),
    key_expression text,
    expression_key boolean not null default false,
    usable_for_column_predicate boolean not null default true,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (access_path_id, ordinal_position)
);

```

```sql
create table l0_constraint (
    id varchar(36) primary key,
    stable_key varchar(512) not null unique,
    relation_id varchar(36) not null references l0_relation(id) on delete cascade,
    constraint_schema varchar(128) not null,
    constraint_name varchar(128) not null,
    constraint_kind varchar(32) not null check (constraint_kind in ('PRIMARY_KEY', 'UNIQUE', 'FOREIGN_KEY', 'CHECK')),
    enforced varchar(32),
    referenced_constraint_schema varchar(128),
    referenced_constraint_name varchar(128),
    referenced_relation_id varchar(36) references l0_relation(id),
    match_option varchar(32),
    update_rule varchar(32),
    delete_rule varchar(32),
    last_imported_at timestamp not null,
    import_generation bigint not null,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (constraint_schema, constraint_name)
);

create table l0_constraint_key_part (
    id varchar(36) primary key,
    constraint_id varchar(36) not null references l0_constraint(id) on delete cascade,
    ordinal_position integer not null,
    column_name varchar(128) not null,
    referenced_column_name varchar(128),
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (constraint_id, ordinal_position)
);

create table l0_relation_dependency (
    id varchar(36) primary key,
    derived_relation_id varchar(36) not null references l0_relation(id) on delete cascade,
    target_relation_id varchar(36) references l0_relation(id),
    target_sql_schema varchar(128) not null,
    target_sql_name varchar(128) not null,
    dependency_kind varchar(32) not null check (dependency_kind in ('VIEW_DEPENDENCY', 'LF_BASE', 'JLF_BASE', 'UNKNOWN')),
    evidence_source varchar(64) not null,
    diagnostic_code varchar(128),
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (derived_relation_id, target_sql_schema, target_sql_name, dependency_kind)
);

create table metadata_set_input_sql_name (
    id varchar(36) primary key,
    set_id varchar(36) not null references metadata_set(id) on delete cascade,
    ordinal_position integer not null,
    sql_schema varchar(128) not null,
    sql_name varchar(128) not null,
    include_related_access_paths boolean not null default true,
    include_related_derived_relations boolean not null default false,
    last_status varchar(32) not null check (last_status in ('PENDING', 'IMPORTED', 'MISSING', 'NON_IMPORTABLE', 'ERROR')),
    last_diagnostic_code varchar(128),
    last_target_relation_id varchar(36) references l0_relation(id),
    last_target_access_path_id varchar(36) references l0_access_path(id),
    last_imported_at timestamp,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (set_id, sql_schema, sql_name),
    unique (set_id, ordinal_position)
);

create table metadata_virtual_schema_namespace (
    id varchar(36) primary key,
    set_id varchar(36) not null references metadata_set(id) on delete cascade,
    namespace_name varchar(128) not null,
    label varchar(256) not null,
    description varchar(2000),
    sort_order integer not null default 0,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (set_id, namespace_name)
);

create table metadata_set_member_reference (
    id varchar(36) primary key,
    set_id varchar(36) not null references metadata_set(id) on delete cascade,
    relation_id varchar(36) not null references l0_relation(id) on delete cascade,
    access_path_id varchar(36) references l0_access_path(id) on delete cascade,
    namespace_id varchar(36) references metadata_virtual_schema_namespace(id) on delete set null,
    added_from_input_id varchar(36) references metadata_set_input_sql_name(id) on delete set null,
    member_role varchar(32) not null check (member_role in ('RELATION', 'ACCESS_PATH_REFERENCE')),
    member_target_key varchar(512) not null,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique (set_id, member_target_key)
);

create table l0_diagnostic (
    id varchar(36) primary key,
    severity varchar(16) not null check (severity in ('INFO', 'WARN', 'ERROR')),
    diagnostic_code varchar(128) not null,
    message varchar(4000) not null,
    sql_schema varchar(128),
    sql_name varchar(128),
    input_id varchar(36) references metadata_set_input_sql_name(id) on delete set null,
    relation_id varchar(36) references l0_relation(id) on delete cascade,
    access_path_id varchar(36) references l0_access_path(id) on delete cascade,
    evidence_source varchar(64),
    created_at timestamp not null
);
```

## Repository boundaries

### `MetadataSetRepository`

```java
package com.leumitdb.catalog;

public interface MetadataSetRepository {
    MetadataSet ensureGlobalSet();
    MetadataSet createNamedSet(String name, String displayName, String description);
    Optional<MetadataSet> findById(String setId);
    Optional<MetadataSet> findNamedByName(String name);
    List<MetadataSet> listNamedSets();
    void renameNamedSet(String setId, String name, String displayName);
    void deleteNamedSet(String setId);
}
```

### `MetadataSetInputRepository`

```java
package com.leumitdb.catalog;

public interface MetadataSetInputRepository {
    List<MetadataSetInputSqlName> listBySet(String setId);
    MetadataSetInputSqlName upsertInput(String setId, int ordinal, SqlName sqlName, ImportOptions options);
    void replaceInputs(String setId, List<MetadataSetInputDraft> inputs);
    void markImported(String inputId, String relationId, @Nullable String accessPathId, Instant importedAt);
    void markDiagnostic(String inputId, InputImportStatus status, String diagnosticCode, Instant attemptedAt);
}
```

### `VirtualSchemaNamespaceRepository`

```java
package com.leumitdb.catalog;

public interface VirtualSchemaNamespaceRepository {
    List<VirtualSchemaNamespace> listBySet(String setId);
    VirtualSchemaNamespace upsert(String setId, String namespaceName, String label, String description, int sortOrder);
    void assignMember(String membershipId, @Nullable String namespaceId);
    void delete(String namespaceId);
}
```

### `MetadataSetMembershipRepository`

```java
package com.leumitdb.catalog;

public interface MetadataSetMembershipRepository {
    void ensureGlobalRelationMember(String relationId);
    void ensureNamedRelationMember(String setId, String relationId, @Nullable String inputId);
    void ensureNamedAccessPathReference(String setId, String relationId, String accessPathId, @Nullable String inputId);
    List<MetadataSetMemberReference> listMembers(String setId);
    void removeMember(String setId, String relationId, @Nullable String accessPathId);
}
```

### `L0RelationRepository`

```java
package com.leumitdb.catalog.l0;

public interface L0RelationRepository {
    Optional<L0Relation> findBySqlName(SqlName sqlName);
    Optional<L0Relation> findByStableKey(String stableKey);
    L0Relation upsertResolvedRelation(ResolvedSqlObject resolved, RelationKind relationKind, long generation, Instant observedAt);
    void markMissing(SqlName sqlName, long generation, String diagnosticCode);
}
```

### Child L0 repositories

```java
public interface L0ColumnRepository {
    void replaceColumns(String relationId, List<L0ColumnDraft> columns, long generation);
    List<L0Column> listByRelation(String relationId);
}

public interface L0AccessPathRepository {
    L0AccessPath upsertAccessPath(String baseRelationId, AccessPathDraft draft, long generation);
    void replaceKeyParts(String accessPathId, List<AccessPathKeyPartDraft> keyParts);
    void markNotObservedForRelation(String baseRelationId, long generation);
    List<L0AccessPath> listByBaseRelation(String baseRelationId);
}

public interface L0ConstraintRepository {
    void replaceConstraints(String relationId, List<ConstraintDraft> constraints, long generation);
    List<L0Constraint> listByRelation(String relationId);
}

public interface L0DependencyRepository {
    void replaceDependencies(String derivedRelationId, List<DependencyDraft> dependencies);
    List<L0RelationDependency> listByDerivedRelation(String relationId);
}

public interface L0DiagnosticRepository {
    void add(DiagnosticDraft diagnostic);
    List<L0Diagnostic> listForInput(String inputId);
    List<L0Diagnostic> listForRelation(String relationId);
}
```

### `MetadataCatalogRepository` transaction boundary

```java
package com.leumitdb.catalog;

public interface MetadataCatalogRepository {
    <T> T inImportTransaction(Callable<T> work);
    ImportGeneration nextImportGeneration();
}
```

Implementation rule: `L0MetadataImportService` does not individually commit relation, column, access path, and set membership writes. `MetadataCatalogService` opens one transaction for the requested import/refresh operation and delegates to repositories inside that transaction.

## Delete and refresh behavior

- Deleting a named set cascades only set-owned rows: inputs, virtual namespaces, and member references.
- Global L0 rows are retained until an explicit future garbage-collection operation is specified.
- Refresh replaces child rows for the refreshed relation where the child source is fully observed (`columns`, formal constraints, view dependencies).
- Refresh marks access paths from previous generations with a diagnostic before removing or hiding them if the current source no longer observes them.
- Input rows remain even if the source object is missing; their `last_status` records the failure.

## Query shapes required by higher layers

```java
public interface GlobalMetadataStore {
    List<L0RelationAggregate> listGlobalRelations();
    Optional<L0RelationAggregate> findGlobalRelation(SqlName sqlName);
    List<L0AccessPath> listAccessPathsForRelation(String relationId);
}

public interface MetadataSetStore {
    MetadataSetView loadSet(String setId);
    MetadataSetView loadGlobalSet();
}
```

`L0RelationAggregate` includes relation, columns, access paths/key parts, constraints/key parts, dependencies, and diagnostics. It does not include named set inputs unless the caller loads a set view.

## Fixture-backed repository checks

- `same object in two named sets`: import `LDBFIX.CUSTPF` into sets `Claims` and `Ops`; assert one `l0_relation` row and two `metadata_set_member_reference` rows with `member_target_key = 'RELATION:' || relation_id`.
- `direct IX import`: input `LDBFIX.CUSTIX1`; assert input row points to base relation and access path, not a separate IX relation.
- `virtual namespace`: assign `LDBFIX.CUSTPF` to namespace `claims`; assert the namespace row is one-level and the relation id is unchanged.
- `delete named set`: delete `Claims`; assert `l0_relation` remains and only `Claims` references are removed.
