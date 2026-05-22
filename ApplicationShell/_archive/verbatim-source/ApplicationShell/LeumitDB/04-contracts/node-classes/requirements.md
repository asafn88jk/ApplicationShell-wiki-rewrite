---
id: leumitdb-node-classes-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/node-classes/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Node Classes Requirements

These requirements trace the node-class schemas, activity-tree examples, tests, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]]. Icon ids, persisted id formats, sort order, and drag/drop policy remain governed by [[ApplicationShell/LeumitDB/04-contracts/node-classes/open-gaps]].

## Requirements

- REQ-node-classes-manifest-shape: `schemas/node-class-manifest.schema.json` requires `contractId: leumitdb.node-classes`, semantic `version`, at least four activities, and at least twelve node classes.
- REQ-node-classes-activity-ownership: Activity roots preserve the product boundaries: Connections owns connection profiles, Metadata Catalog owns metadata sets and imported metadata, Virtual Databases owns authoring nodes, and Management owns server instances and saved states.
- REQ-node-classes-one-editor-surface: Every editable node class has exactly one `editorSurfaceSet` whose default binding and variant bindings resolve to surface bindings.
- REQ-node-classes-tree-node-kinds: `schemas/activity-tree-node.schema.json` allows only declared domain/runtime/recovery node kinds and matching surface binding ids.
- REQ-node-classes-no-settings-nodes: Settings are not node classes or activity tree nodes and remain in OverlayHost/modal registration.
- REQ-node-classes-metadata-input-properties: Metadata set input SQL names are properties on `metadataSet`, not activity tree child nodes.

## Acceptance Criteria

- AC-node-classes-valid-manifest: `examples/valid-node-class-manifest.json` validates with `schemas/node-class-manifest.schema.json`.
- AC-node-classes-valid-activities: The valid Connections, Metadata Catalog, Virtual Databases, and Management activity examples validate with `schemas/activity-tree-node.schema.json`.
- AC-node-classes-settings-rejected: `examples/invalid-settings-node.json` is rejected because Settings belong to OverlayHost/modal registration.
- AC-node-classes-metadata-input-rejected: `examples/invalid-metadata-input-tree-node.json` is rejected because metadata input SQL names are properties.
- AC-node-classes-reference-resolution: Every node class editor surface binding and command id resolves in the corresponding surface-bindings and commands packs.
