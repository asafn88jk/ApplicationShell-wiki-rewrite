# 03 — Catalog Surface Matrix

## Surface capability matrix

| Need                           | Preferred surface                             | Supplement                      | Notes                             |
| ------------------------------ | --------------------------------------------- | ------------------------------- | --------------------------------- |
| Library/object inventory       | `QSYS2.OBJECT_STATISTICS`                     | `QSYS2.SYSSCHEMAS`, CL commands | object inventory                  |
| Current job library list       | `QSYS2.LIBRARY_LIST_INFO`                     | JDBC connection properties      | runtime session                   |
| File classification            | `QSYS2.SYSFILES`, `QSYS2.SYSTABLES`           | QDBRTVFD                        | cross-check when needed           |
| Physical vs logical file       | `SYSTABLES.TABLE_TYPE`, `SYSFILES`            | QDBRTVFD                        | classification                    |
| Source physical file detection | `SYSTABLES.FILE_TYPE`, `SYSFILES`             | object metadata                 | source-file detection             |
| Columns/fields                 | QSYS2/JDBC metadata                           | QDBRTVFD/JT400 record facts     | public L0 uses SQL-visible fields |
| DDS-specific field attributes  | QDBRTVFD                                      | `SYSCOLUMNS2` when enhanced     | diagnostic/enrichment             |
| SQL long names                 | `SYSTABLES`, `SYSCOLUMNS2`, SQL catalog       | client metadata                 | SQL-visible naming                |
| System short names             | `SYSTEM_TABLE_NAME`, `SYSTEM_COLUMN_NAME`     | QDBRTVFD/JT400                  | diagnostics/enrichment            |
| SQL constraints                | `SYSKEYCST`, `SYSREFCST`, `SYSCST*`           | JDBC DatabaseMetaData           | formal constraints                |
| Access path/index keys         | `SYSKEYS`, `SYSINDEXES`, `SYSPARTITIONINDEX*` | QDBRTVFD/DSPFD                  | ordered key tuples                |
| Logical file base PF mapping   | QDBRTVFD/DSPFD                                | QSYS2 where available           | derived-relation diagnostics      |
| Multi-member files             | `SYSMEMBERSTAT`, `SYSPARTITIONSTAT`           | DSPFD/QDBRTVFD                  | member statistics                 |
| Generated DDL                  | `QSYS2.GENERATE_SQL`                          | manual DDL reconstruction       | DDL text                          |
| Journal/CDC hints              | `DISPLAY_JOURNAL`, journal services           | CL/DSPJRN                       | observed journal entries          |
| Maintained Temporary Indexes   | `QSYS2.MTI_INFO`                              | optimizer/plan cache            | diagnostic only                   |
| SQL parse dependencies         | `QSYS2.PARSE_STATEMENT`                       | Calcite parser                  | diagnostic/tooling                |

## Import pass design

### Pass A — System/service capability discovery

1. Query `QSYS2.SERVICES_INFO`.
2. Query release/PTF facts where available.
3. Store available service set and columns.
4. Set feature flags for later probes.

### Pass B — Object/library discovery

1. Query target libraries with `OBJECT_STATISTICS`.
2. Filter object types: `*FILE`, `*DTAARA`, `*PGM`, `*SRVPGM`, `*JRN`, `*OUTQ` as needed.
3. Keep only database file families for catalog import; store non-file objects as environment facts.

### Pass C — Database file catalog

1. Query `SYSTABLES` and `SYSFILES`.
2. Classify PF/LF/table/view/alias/source file.
3. Capture system and SQL names.

### Pass D — SQL-visible columns and optional native enrichment

1. Query QSYS2/JDBC SQL-visible columns for public L0.
2. Run QDBRTVFD or JT400 record format retrieval only for diagnostics or enrichment.
3. Emit reconciliation records for mismatches.

### Pass E — Constraints/access paths/relationships

1. Import SQL constraints from `SYSKEYCST`, `SYSREFCST`, `SYSCST*`.
2. Import SQL indexes/keys from `SYSINDEXES`, `SYSKEYS`, partition index views.
3. Import LF/JLF/MFLF/access-path facts from QDBRTVFD/DSPFD-like data.
4. Emit relationship suggestions from heuristics; do not create formal constraints from them.

### Pass F — Data samples/probes

1. Sample rows with strict limits.
2. Decode CCSID/bidi probes for selected char fields.
3. Run date/boolean heuristics as proposals only.
