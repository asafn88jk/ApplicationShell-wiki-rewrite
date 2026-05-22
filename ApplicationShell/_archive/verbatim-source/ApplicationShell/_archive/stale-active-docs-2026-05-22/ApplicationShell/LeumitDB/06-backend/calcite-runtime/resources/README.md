---
id: leumitdb-backend-calcite-runtime-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]].

## Local resources

- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql]] - no-mock smoke query for Avatica/Calcite runtime.

- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide]]

## Shared resources used

- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/**`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/calcite/runtime/**`
