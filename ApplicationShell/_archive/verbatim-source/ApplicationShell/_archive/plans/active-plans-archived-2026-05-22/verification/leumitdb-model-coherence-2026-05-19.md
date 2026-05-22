---
id: leumitdb-model-coherence-2026-05-19
status: draft
kind: verification
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md
  - ApplicationShell/LeumitDB/05-frontend/frontend-root.md
testingDeps: []
date: 2026-05-19
---

# LeumitDB Model Coherence Cleanup - 2026-05-19

## Scope

Worker G checked the owned model-coherence surface for stale Virtual Databases terminology that conflicted with the current L1/L2/L3 authoring model in [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]].

Owned paths reviewed:

- [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish]]
- [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-serve]]
- [[ApplicationShell/LeumitDB/05-frontend/frontend-root]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
- [[ApplicationShell/implementation-detail-map]]

## Safe fixes applied

- Replaced the old Virtual Databases seed terms `schema` and `sql object` with `schema namespace`, `L1 mapping`, `L2 object`, and `L3 saved query` in [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish]].
- Replaced the old flow assertion `schemas and SQL objects` with `L1 mappings and L2/L3 schema namespaces` in [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish]].
- Replaced `schema count` / generated `schemas/tables count` wording with `L2/L3 namespace/object counts` in [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish]].
- Replaced stale planned frontend module names `schemaNodeClass`, `sqlObjectNodeClass`, `schemaTableBinding`, `sqlObjectCodeBinding`, and `sqlObjectCodeBinding.test` with L1/L2/L3-aware planned modules in [[ApplicationShell/LeumitDB/05-frontend/frontend-root]].
- Clarified the Management toolbar label from `Activate compiled schema` to `Activate compiled virtual database` while preserving the existing `activateCompiledSchema` command id in [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]].

## Remaining stale terms note

No product-model use of old `sqlObject` wording remains in the owned files; the audit bullets above intentionally quote replaced terms. Remaining `schema` wording in the owned files is intentional when it means one of these current concepts:

- `schema namespace` / `vdbSchemaNamespace`, the current one-level UI and Avatica namespace container for L2/L3 objects;
- Metadata Catalog `schemaNamespace`, the L0 catalog grouping container;
- Calcite schema/runtime terminology in [[ApplicationShell/implementation-detail-map]] and backend spec links such as `schema-compile-publish`;
- the stable command id `activateCompiledSchema`, which is referenced by existing contracts outside this worker scope.

Potential additional stale `schema -> sqlObject` references exist outside this worker-owned file set, especially older architecture/contribution notes. They were not changed here to avoid crossing lane ownership.
