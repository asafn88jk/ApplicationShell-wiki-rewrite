---
id: leumitdb-06-backend-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# Backend Shared Resources

Shared curated resources for backend specs. Spec-local resources live under each backend spec directory.

Rules:

- shared leaf notes are reusable by more than one spec;
- spec-local compilation notes link shared resources instead of repeating them;
- leaf notes have one upstream `sourcePath`;
- compilation notes use `sourceResources` only.

## Shared resources

- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/access-paths-key-tuples]]
- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/dds-sql-type-mapper]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/l0-catalog-service]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/qsys2-catalog-service]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/namespace-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/access-path-collector]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/jetv3-qsys2-l0-pack/code/calcite-type-mapper]]
