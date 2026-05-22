# 01 — IBM i Layered Background

## Purpose

This section exists only to prevent wrong L0 modeling. The public L0 DTOs do not preserve DDS-native vocabulary.

## Native object substrate

IBM i inherited a library/object/file model. Database objects live inside libraries and have system names. Many database artifacts appear as `*FILE` objects even when their SQL meaning differs. QSYS2 catalog views expose this SQL/native overlap; `SYSFILES` is the key disambiguation point for SQL-visible import work. Source: IBM QSYS2.SYSFILES documentation: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view.

## DDS/native terms

Native DDS terminology distinguishes physical files and logical files:

- PF: row-bearing native physical file.
- LF: native logical file over one or more physical files.
- Join LF: native join logical file over multiple physical files.
- Keyed PF/LF: native object with an access path.

DDS join logical files exist and combine fields from multiple physical files. Source: IBM DDS join logical file documentation: https://www.ibm.com/docs/en/i/7.4.0?topic=dds-join-logical-files-in.

DDS-era keys and access paths do not equal formal SQL foreign keys. Native key similarity is not imported as a relationship.

## SQL/Db2 for i layer

Db2 for i adds SQL tables, views, indexes, constraints, and SQL names over the IBM i object substrate. SQL tables are first-class relations. SQL views are derived relations. SQL indexes are access-path providers. IBM catalog views expose tables, views, indexes, columns, keys, and constraints. Source: IBM Db2 for i catalog views: https://www.ibm.com/docs/en/i/7.5.0?topic=reference-db2-i-catalog-views.

## Disambiguation rules

The importer uses these rules internally:

| Native/historical artifact | Public L0 interpretation |
|---|---|
| SQL table | `L0Relation(kind = BASE)` |
| DDS PF visible through SQL | `L0Relation(kind = BASE)` |
| SQL view | `L0Relation(kind = DERIVED)` |
| DDS LF explicitly imported as selectable SQL relation | `L0Relation(kind = DERIVED)` |
| DDS join LF explicitly imported as selectable SQL relation | `L0Relation(kind = DERIVED)` |
| SQL index / IX | `L0AccessPath` only |
| Keyed native access structure discovered through QSYS2 | `L0AccessPath` candidate |

The public ontology uses relation/access-path/dependency/constraint terms only.
