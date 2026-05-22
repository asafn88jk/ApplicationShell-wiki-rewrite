# 03 — QSYS2 Import Strategy

## Primary sources

Use QSYS2/JDBC for:

1. Target SQL-name resolution.
2. Base/derived/access-path classification.
3. SQL-visible columns and data types.
4. Formal PK, unique, FK, and check constraints.
5. SQL indexes and ordered key tuples.
6. View/dependency edges where available.
7. Related access-path discovery.

Primary catalog references:
- Db2 for i catalog views: https://www.ibm.com/docs/en/i/7.5.0?topic=reference-db2-i-catalog-views
- SYSFILES: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
- SYSTABLES: https://www.ibm.com/docs/en/i/7.4.0?topic=views-systables
- SYSCOLUMNS: https://www.ibm.com/docs/en/i/7.6.0?topic=views-syscolumns
- SYSINDEXES: https://www.ibm.com/docs/en/i/7.4.0?topic=views-sysindexes
- SYSKEYS: https://www.ibm.com/docs/en/i/7.4.0?topic=views-syskeys

## Sources excluded as primary schema sources

Do not use these as public L0 schema sources for this simplified strategy:

- QDBRTVFD
- DDS source parsing
- DSPFD / DSPFFD output
- JT400 native metadata descriptions

The importer records a diagnostic when QSYS2 lacks enough detail for a desired enrichment.

## SQL-native tables and views

SQL tables enter as `BASE_RELATION`.

SQL views enter as `DERIVED_RELATION`.

SQL view dependencies enter as `L0RelationDependency` where QSYS2 exposes them. The dependency edge is not an FK. A view dependency says “this derived relation depends on that base or derived relation.”

## Formal relationships

Formal relationship import comes from SQL/Db2 constraints only:

- Primary keys
- Unique constraints
- Foreign keys
- Check constraints

DDS keys, LF keys, index names, and column-name similarity do not create FK relationships.

## Index/access-path import

SQL indexes enter as `L0AccessPath`. `SYSINDEXES` identifies the index and associated base table; `SYSKEYS` supplies ordered key columns. Sources: IBM SYSINDEXES documentation https://www.ibm.com/docs/en/i/7.4.0?topic=views-sysindexes; IBM SYSKEYS documentation https://www.ibm.com/docs/en/i/7.4.0?topic=views-syskeys; IBM CREATE INDEX documentation https://www.ibm.com/docs/en/i/7.4.0?topic=statements-create-index.
