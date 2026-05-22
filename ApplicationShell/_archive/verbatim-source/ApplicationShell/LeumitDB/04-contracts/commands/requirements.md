---
id: leumitdb-commands-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/commands/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Commands Requirements

These requirements trace the current schemas, registry, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]. Command-specific payload DTO field lists remain governed by [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps]].

## Requirements

- REQ-commands-stable-command-ids: `schemas/command-id.schema.json` and `commands/command-registry.yaml` define the accepted LeumitDB command id set; ids outside that set, such as `importIbmiMetadata`, are invalid.
- REQ-commands-request-envelope: `schemas/command-request.schema.json` requires `commandId` and `source`, allows primary and secondary selection references, supports `kind: preview|apply` and `requestId`, and keeps `payload` opaque until command-specific DTO gaps are resolved.
- REQ-commands-result-envelope: `schemas/command-result.schema.json` constrains command results to `status: previewed|applied|rejected` with optional message, validation issues, changed resources, focus, Panel, toast, and operation overlay routing fields.
- REQ-commands-runtime-boundary: Commands dispatch through the SemanticShell command runtime, and saved-data changes go through command runtime unless another LeumitDB contract declares an explicit CRUD API.
- REQ-commands-activity-boundaries: The registry preserves activity ownership: connection profile commands and connect/disconnect stay in Connections, metadata import/refresh use the active runtime connection, virtual database authoring/compile/publish stay in Virtual Databases, and Avatica server commands stay in Management.
- REQ-commands-secret-exclusion: Command request examples and command rules must not carry IBM i passwords, Avatica passwords, or generic password fields.

## Acceptance Criteria

- AC-commands-valid-import-request: `examples/valid-import-command-request.json` validates against `schemas/command-request.schema.json` with `commandId: importMetadata`, `kind: apply`, and a metadata catalog primary selection.
- AC-commands-invalid-id-rejected: `examples/invalid-command-id.json` fails validation because `importIbmiMetadata` is not declared by `schemas/command-id.schema.json`.
- AC-commands-registry-schema-alignment: Every id in `commands/command-registry.yaml` is present in `schemas/command-id.schema.json`, with overlay and active-runtime flags matching the registry rows.
- AC-commands-rejected-result-shape: `examples/valid-rejected-result.json` validates as a rejected result with validation issues and no implied partial saved-data success.
- AC-commands-no-secret-payloads: No command request example contains `password`, `ibmiPassword`, or `avaticaPassword` keys.
