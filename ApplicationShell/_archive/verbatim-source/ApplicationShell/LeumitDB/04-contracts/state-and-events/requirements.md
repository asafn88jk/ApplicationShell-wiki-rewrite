---
id: leumitdb-state-and-events-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/state-and-events/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB State And Events Requirements

These requirements trace the query key, primary selection, product event schemas, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]]. Secondary selection schemas and event transport details remain governed by [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps]].

## Requirements

- REQ-state-and-events-query-key-prefix: `schemas/query-key.schema.json` defines LeumitDB query keys as arrays whose first item is `leumitdb` and whose second item is a declared frontend resource key such as `metadataSetGraph` or `serverStatus`.
- REQ-state-and-events-primary-selection: `schemas/primary-selection.schema.json` identifies UI focus with `activityId`, `nodeKind`, and `nodeId` for declared LeumitDB activities and node kinds.
- REQ-state-and-events-product-event-envelope: `schemas/product-event.schema.json` constrains product events to the declared `leumitdb.` event shapes for active connection change, metadata import/refresh start, and virtual database publish.
- REQ-state-and-events-no-object-bodies: Product events notify shell parts after commands and do not carry saved objects, metadata object bodies, or passwords.
- REQ-state-and-events-command-boundary: Saved data changes still go through backend commands or explicitly declared APIs, not through product event payloads.

## Acceptance Criteria

- AC-state-and-events-valid-product-event: `examples/valid-product-event.json` validates against `schemas/product-event.schema.json`.
- AC-state-and-events-valid-query-key: `examples/valid-query-key.json` validates against `schemas/query-key.schema.json`.
- AC-state-and-events-invalid-password: `examples/invalid-product-event-password.json` fails validation because product events do not carry undeclared password fields.
- AC-state-and-events-prefix-check: Every declared LeumitDB product event type starts with `leumitdb.`.
- AC-state-and-events-query-invalidates-not-mutate: Product events do not replace command-driven saved-data mutation or query invalidation behavior.
