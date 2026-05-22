---
id: leumitdb-backend-ibmi-metadata-catalog-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|IBM i Metadata Catalog]].

## Execution packet resources

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/checks/no-mock-and-fixture-checks]]

## QSYS2/JDBC one-source leaf resources

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata]]

## Snippet resources

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier]]

## Shared resources used

- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/access-paths-key-tuples]]
- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/qsys2-catalog-service]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/l0-catalog-service]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/**`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/catalog/**`
- `ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/**`
- `ApplicationShell/backend/src/test/resources/ibmi-metadata/**`
