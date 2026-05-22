# 09 — Open Risks and Non-goals

## Non-goals

- No native-object workbench.
- No public DTO preservation of DDS-native source history.
- No QDBRTVFD-based public L0 import path.
- No DDS source parser.
- No DSPFD/DSPFFD scraper.
- No JT400-native public schema fields.
- No automatic PF-to-LF query target substitution.
- No inferred FK from names, LF joins, or key similarity.

## Risks

## QSYS2 release variation

Column availability can vary across IBM i releases. The importer records diagnostics for missing catalog columns and uses release-specific SQL snippets behind the repository API boundary.

## Large object mapping

Calcite-facing types for CLOB/BLOB/DBCLOB/XML require an explicit mapping policy. The DTO preserves source SQL type names so display and future pushdown behavior remain explainable.

## View dependencies

Dependency metadata is imported when QSYS2 exposes it. A view dependency is not a foreign key.

## Access path classification

Some keyed native structures exposed through QSYS2 lack enough evidence for safe classification. The importer records access-path diagnostics instead of polluting semantic DTOs.

## Constraint completeness

Formal FKs are imported from SQL/Db2 constraints. Legacy DDS relationships that exist only in program logic remain outside L0 formal constraints.
