---
id: leumitdb-function-packs-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Function Packs Requirements

## Requirements

- REQ-function-packs-admin-authoring: Only admin users can create, edit source, compile, publish, or retire function packs.
- REQ-function-packs-public-use: Published function pack versions are usable by authenticated users through VDB SQL.
- REQ-function-packs-code-editor: Java source editing uses SemanticShell code editor binding with `languageId: java` and `hostOwner: shell`.
- REQ-function-packs-version-pin: Compiled VDB artifacts store function pack version IDs.
- REQ-function-packs-immutable-published: Published function pack versions are immutable.

## Acceptance Criteria

- AC-function-packs-valid-version: `examples/valid-function-pack-version.json` validates against `schemas/function-pack-version.schema.json`.
- AC-function-packs-invalid-user-authored: `examples/invalid-user-authored.json` fails because `authoringScope` is not `admin`.
- AC-function-packs-vdb-pin: VDB compile output includes selected function pack version IDs when functions are used.
