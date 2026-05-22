# 02 — QSYS vs QSYS2 Reference

## Working model

| Surface | What it is | Use in JETv3 | Do not use it for |
|---|---|---|---|
| `QSYS` | System library/object namespace; contains many native OS objects and low-level DB cross-reference files | Native identity, system names, old object-space references | Direct casual querying as the only catalog facade |
| `QSYS2` | Db2 for i catalog views, services, table functions, procedures | SQL discovery, service inventory, metadata enrichment, admin probes | Canonical DDS record-format truth where QDBRTVFD is available |
| `SYSIBM` | SQL standard-ish/catalog compatibility schema | JDBC/ODBC metadata compatibility, generic client metadata | Native DDS-specific semantics |
| `SYSTOOLS` | IBM-provided examples and helper services | Study/reference for service usage | Durable application dependency without explicit allowlist |
| `QTEMP` | Per-job temporary library/session scope | Session fixtures and scratch | Persistent workbench truth |
| User libraries | Application libraries/schemas | Catalog import targets | Unqualified identity without naming mode |

## QSYS2 families useful to JETv3

### Database catalog

- `QSYS2.SYSTABLES`
- `QSYS2.SYSFILES`
- `QSYS2.SYSCOLUMNS2`
- `QSYS2.SYSINDEXES`
- `QSYS2.SYSKEYS`
- `QSYS2.SYSKEYCST`
- `QSYS2.SYSREFCST`
- `QSYS2.SYSMEMBERSTAT`
- `QSYS2.SYSPARTITIONSTAT`
- `QSYS2.SYSTABLESTAT`
- `QSYS2.SYSTABLEINDEXSTAT`

### IBM i services

- `QSYS2.SERVICES_INFO`
- `QSYS2.OBJECT_STATISTICS`
- `QSYS2.LIBRARY_LIST_INFO`
- `QSYS2.LIBRARY_INFO`
- `QSYS2.DISPLAY_JOURNAL`
- `QSYS2.MTI_INFO`
- `QSYS2.GENERATE_SQL`
- `QSYS2.PARSE_STATEMENT`

## Architecture stance

`QSYS2` is a **queryable control plane** over IBM i, not an ontology. JETv3 should not make `QSYS2` its semantic truth. It should store observed facts and attach:

```yaml
source_surface: QSYS2.SYSCOLUMNS2
source_authority: supplementary_catalog
observed_at: 2026-05-15T00:00:00Z
ibmi_release: "7.4"
db2_group_level: "SF99704 level unknown"
confidence: catalog_observed
```

For QDBRTVFD/JT400 facts:

```yaml
source_surface: QDBRTVFD
source_authority: canonical_record_format
confidence: dds_record_truth
```

## Data ownership split

```text
IBM i system
  QSYS/QSYS2/DDS/JT400 observations
      ↓
L0MetadataSnapshot
  immutable imported facts + provenance
      ↓
L1ProjectionDefinition
  authored transformations, aliases, unpacking, grouping
      ↓
Emitted artifacts
  Calcite schema/model, SQL preview, graph/Jena facts, frontend read models
```
