# Recommended Architecture Decisions

## Forced decisions

| # | Decision | Recommendation | Rationale |
|---:|---|---|---|
| 1 | Where Calcite runs | sidecar JVM | keeps virtual DB runtime close to Avatica endpoint and IBM i row access |
| 2 | Calcite model construction | programmatic `SchemaFactory` canonical; generated JSON only diagnostic | dynamic L0/L1 overlays need runtime service access |
| 3 | `LIB.FILE` mapping | catalog = context, schema = `RAW_<LIB>`, table = file/projection | preserves IBM i namespace without blocking L1/L2 |
| 4 | L1 areas | `L1_<AREA>` schemas | area becomes SQL namespace |
| 5 | Relationship overlays | one overlay rendered to UI, planner, JDBC, future AFSQL | prevents metadata drift |
| 6 | Avatica PK/FK/index metadata | custom/decorated `Meta` required | planner `Statistic` is not enough for `DatabaseMetaData` |
| 7 | LF/IX exposure | indexes/access paths first; LF as table/view only when projection semantics require it | avoids incorrect table duplication |
| 8 | AFSQL seam | protocol-neutral metadata + result batch services | enables later Flight SQL without redoing Calcite |
| 9 | Minimum spikes | Calcite schema/statistic, Avatica metadata, field transforms, LF/IX collation, AFSQL DTO mapping | proves risky seams independently |

## Decision detail

### D1 — Calcite in sidecar JVM

Implement Calcite inside the sidecar process that exposes Avatica. Do not split Calcite into backend/app unless lifecycle, credentials, and row-access isolation are already solved. A sidecar can be restarted/refreshed per virtual catalog context and can own IBM i driver/runtime dependencies.

### D2 — Programmatic schema construction

Use generated DTOs and programmatic schemas. Static model files are useful for debug:

- saved repro model
- integration fixture
- documentation artifact

They are not the source of truth.

### D3 — Catalog/schema/table identity

```text
JETCTX_SALES.RAW_ARLIB.CUSTMAST
JETCTX_SALES.L1_CRM.CUSTOMER
JETCTX_SALES.L2_REPORTING.ACTIVE_CUSTOMER_BALANCE
```

Do not expose `ibmSystem` as part of catalog identity. Store system/connection alias in metadata.

### D4 — LF/IX semantics

LF/IX metadata is useful immediately for:

- client index display
- planner collations
- uniqueness metadata
- source lineage

Physical access path selection is not immediate.

### D5 — Avatica metadata

The sidecar must satisfy both SQL execution and client metadata. `JetAvaticaMeta` should delegate statement execution to `JdbcMeta`/Calcite JDBC and override metadata methods through `VirtualCatalogMetadataService`.

### D6 — AFSQL

Add only DTO seams and tests now. Avoid adding an Arrow runtime dependency unless a specific consumer requires it.

## Anti-decisions

Do not:

- treat QSYS2 catalog as sole DDS truth
- make JT400 type conversion equal semantic type
- use frontend state as metadata truth
- introduce a relational persistence store for IBM i truth in this slice
- expose LF join/select semantics as simple indexes
- assume DBeaver can infer overlays from query results
- assume Calcite statistics automatically appear in Avatica metadata
