# Calcite / Avatica / Arrow Flight SQL Implementation Pack

Generated: 2026-05-15T00:12:30Z  
Mode: self-contained reference pack; no JETv3 repository reads, writes, or assumptions beyond the supplied architectural intent.

## Purpose

This pack is a dense implementation reference for a Calcite-first virtual database sidecar:

- **Calcite** is the runtime SQL model, type system bridge, adapter/planner boundary, and query executor integration point.
- **Avatica** is the first external exposure layer for JDBC clients.
- **Arrow Flight SQL** is a future transport and metadata protocol, not the initial implementation target.
- **IBM i DDS / PF / LF / IX metadata** is mapped into a stable virtual catalog and projection model without collapsing native DDS facts, SQL-visible facts, JT400 conversion hints, and L1 semantic fields.

## Artifact list

| File | Role |
|---|---|
| `01_executive_summary.md` | recommended decisions and one-page architecture position |
| `02_calcite_terms_glossary.md` | concise Calcite/Avatica/AFSQL technical glossary |
| `03_current_architecture_model.md` | repo-neutral sidecar architecture model |
| `04_ibmi_dds_pf_lf_ix_context.md` | IBM i DDS/PF/LF/IX reference and catalog matrix |
| `05_namespace_mapping_strategy.md` | forced catalog/schema/table naming strategy |
| `06_l0_l1_to_calcite_mapping.md` | mapping matrix and Calcite code sketches |
| `07_field_transform_unpack_mapping_model.md` | field transform/unpack/compose/mapping model |
| `08_relationship_overlay_to_calcite_and_jdbc_metadata.md` | PK/FK overlay mapping to Calcite, Avatica, AFSQL |
| `09_lf_ix_query_optimization_strategy.md` | LF/IX metadata vs physical access path strategy |
| `10_avatica_sidecar_design.md` | Avatica embedding and custom `Meta` design |
| `11_afsql_future_proofing_design.md` | Arrow Flight SQL seam and mapping table |
| `12_recommended_architecture_decisions.md` | lock decisions before implementation |
| `13_phase_plan_for_implementation.md` | implementation phases, not a cold-exec plan |
| `14_spike_plan_and_test_matrix.md` | proof spikes and tests |
| `15_risks_unknowns_and_blockers.md` | risks and verification blockers |
| `resources/source_index.md` | prioritized authoritative source list |
| `resources/source_extracts.md` | compact paraphrased source notes |
| `diagrams/*.mmd` | Mermaid diagrams |

## Core decision summary

| Decision | Recommendation |
|---|---|
| Calcite location | run Calcite inside the IBM i virtual database sidecar JVM |
| Calcite model construction | use programmatic `SchemaFactory` as canonical runtime builder; generated model files only for diagnostics/demo |
| SQL catalog | catalog = JETv3 virtual database context id, not IBM system name |
| SQL schema | schema = logical namespace: `RAW_<library>`, `L1_<area>`, `L2_<area>` |
| SQL table | table = projection/table name; native `LIB.FILE.MEMBER` stored as metadata |
| Relationship overlay | one canonical overlay feeds UI, Calcite planner metadata, Avatica metadata, and future AFSQL metadata |
| Avatica metadata | implement custom `Meta` or metadata-decorating `JdbcMeta`; do not assume planner `Statistic` becomes JDBC metadata |
| LF/IX phase 1 | expose as metadata/indexes/collations; defer physical access-path selection to a spike |
| AFSQL | design metadata/result abstractions now; do not implement Flight SQL server now |

## Source model

This pack embeds source URLs directly in the Markdown files. It avoids vendoring complete external documents.


## Primary source set

### Apache Calcite
- Calcite overview/docs: https://calcite.apache.org/docs/
- Calcite model docs: https://calcite.apache.org/docs/model.html
- Calcite adapter docs: https://calcite.apache.org/docs/adapter.html
- `Schema`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Schema.html
- `SchemaPlus`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaPlus.html
- `SchemaFactory`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaFactory.html
- `Table`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Table.html
- `ScannableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/ScannableTable.html
- `FilterableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/FilterableTable.html
- `ProjectableFilterableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/ProjectableFilterableTable.html
- `TranslatableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/TranslatableTable.html
- `Statistic`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Statistic.html
- `Statistics`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Statistics.html
- `RelCollation`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelCollation.html
- `RelReferentialConstraint`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelReferentialConstraint.html
- `SqlValidator`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/sql/validate/SqlValidator.html

### Apache Calcite Avatica
- Avatica overview: https://calcite.apache.org/avatica/
- Avatica client reference: https://calcite.apache.org/avatica/docs/client_reference.html
- Avatica server reference: https://calcite.apache.org/avatica/docs/server_reference.html
- Avatica `Meta`: https://calcite.apache.org/avatica/javadocAggregate/org/apache/calcite/avatica/Meta.html
- Avatica `JdbcMeta`: https://calcite.apache.org/avatica/javadocAggregate/org/apache/calcite/avatica/jdbc/JdbcMeta.html
- Avatica remote JDBC driver: https://calcite.apache.org/avatica/docs/client_reference.html

### Apache Arrow / Arrow Flight SQL
- Flight SQL specification: https://arrow.apache.org/docs/format/FlightSql.html
- Arrow Java Flight SQL docs: https://arrow.apache.org/java/main/flight_sql.html
- Arrow Java Flight SQL JDBC driver: https://arrow.apache.org/java/main/flight_sql_jdbc_driver.html
- Arrow ADBC overview: https://arrow.apache.org/adbc/

### IBM i
- IBM i SQL catalog services index: https://www.ibm.com/docs/en/i/7.5.0?topic=database-catalog-views
- `QSYS2.SYSFILES`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
- `QSYS2.SYSTABLES`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-systables-view
- `QSYS2.SYSCOLUMNS2`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-syscolumns2-view
- `QSYS2.SYSINDEXES`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-sysindexes
- `QSYS2.SYSKEYS`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeys
- `QSYS2.SYSKEYCST`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeycst
- DDS database files overview: https://www.ibm.com/docs/en/i/7.5.0?topic=files-database
- DDS physical files: https://www.ibm.com/docs/en/i/7.5.0?topic=files-physical
- DDS logical files: https://www.ibm.com/docs/en/i/7.5.0?topic=files-logical
- Display File Field Description / QDBRTVFD API entry point: https://www.ibm.com/docs/en/i/7.5.0?topic=ssw_ibm_i_75/apis/qdbrtvfd.htm
