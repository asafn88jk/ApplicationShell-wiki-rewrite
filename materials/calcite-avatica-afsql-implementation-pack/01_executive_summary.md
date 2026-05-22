# Executive Summary

## Position

Use **Apache Calcite as the virtual database runtime** for the IBM i workbench. Build a programmatic Calcite schema from JETv3's imported L0 metadata, editable L1 projection definitions, and relationship/access-path overlays. Expose the result first through **Avatica/JDBC**. Keep **Arrow Flight SQL** as a future protocol by stabilizing internal metadata and result-batch abstractions now.

## Non-negotiable separation of concerns

| Layer | Owns | Does not own |
|---|---|---|
| IBM i / DDS import | native object facts, DDS field facts, PF/LF/IX facts, CCSID/native names | semantic projection meaning |
| L0 metadata | imported canonical native facts | user-authored type reinterpretation |
| L1 projection | semantic editable column/projection definitions | physical IBM i truth |
| Relationship overlay | PK/FK/index/relationship intent and provenance | hidden client-specific metadata rendering |
| Calcite runtime | SQL row type, tables, functions, planner metadata, execution hooks | durable truth |
| Avatica | JDBC transport and `DatabaseMetaData` rows | planner truth |
| AFSQL future seam | Arrow-native metadata/result protocol | current execution target |

## Recommended architecture

```text
IBM i DDS/QSYS2/JT400 facts
        |
        v
L0 metadata snapshot  +  relationship/access-path overlays
        |
        v
L1 projection definitions
        |
        v
Projection compiler
        |
        +--> Calcite Schema/SchemaPlus/Table/RelDataType/Statistic
        +--> Avatica metadata DTOs
        +--> future Flight SQL metadata DTOs
        +--> UI/read-model metadata DTOs
```

## Key finding: Avatica metadata is separate from Calcite planner metadata

Calcite `Statistic` can describe unique keys, referential constraints, row counts, collations, and distributions to the planner. JDBC clients such as DBeaver, however, inspect `DatabaseMetaData` through Avatica. A relationship overlay must therefore be rendered twice:

1. **Planner path**: `Table.getStatistic()` → keys, referential constraints, collations.
2. **JDBC metadata path**: Avatica `Meta.getPrimaryKeys`, `getImportedKeys`, `getExportedKeys`, `getCrossReference`, `getIndexInfo`.

Do not assume one path automatically feeds the other.

## Key finding: LF/IX optimization has three different meanings

| Meaning | Implementation |
|---|---|
| JDBC-visible metadata | Avatica `getIndexInfo` rows |
| Planner-visible metadata | Calcite `Statistic.getCollations`, `getKeys`, `getRowCount` |
| Actual IBM i access path selection | adapter/rule/executor logic choosing PF/LF/IX access |

Phase 1 should implement the first two. Physical LF/IX selection should wait for a spike proving that the sidecar can call a specific access path and that Calcite can cost or rewrite toward it.

## Key finding: AFSQL future-proofing is mostly DTO discipline

Do not build an Arrow Flight SQL server now. Instead, make these interfaces protocol-neutral:

- `VirtualCatalogMetadataService`
- `VirtualQueryService`
- `VirtualResultBatch`
- `VirtualTableMetadata`
- `VirtualColumnMetadata`
- `VirtualKeyMetadata`
- `VirtualReferenceMetadata`
- `VirtualIndexMetadata`

Then Avatica metadata methods and future Flight SQL commands can read from the same service.

## Implementation-ready lock list

1. Calcite runs in the sidecar JVM.
2. Programmatic `SchemaFactory` is canonical.
3. Catalog = virtual database context id.
4. Raw native IBM i objects use `RAW_<library>` schemas.
5. L1 areas use `L1_<area>` schemas.
6. L2 derived areas use `L2_<area>` schemas.
7. Native IBM i identity is metadata, not the main SQL namespace.
8. Relationship overlays are all-purpose: UI + planner + JDBC + future AFSQL.
9. Avatica receives custom metadata methods.
10. LF/IX are first metadata/index/collation objects, not physical access paths.
