---
id: resource-leumitdb-validation-flow-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md
relatedSpecs:
  - ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md
  - ApplicationShell/LeumitDB/02-flows/cross-activity/preview-apply-discard.md
  - ApplicationShell/LeumitDB/04-contracts/validation-issues.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/validation/**
  - ApplicationShell/frontend/src/leumitdb/validation/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/validation/**
  - ApplicationShell/frontend/tests/leumitdb/validation/**
implementationDeps: []
testingDeps: []
---

# Validation Flow Guide

## Purpose

Guide validation flow implementation without turning proposals into immediate saved changes.

## Inputs

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide]]

## Combined rule/model

```text
Save/compile/publish/import command
  -> projects current saved/application data when needed
  -> runs product and graph checks
  -> returns blocking issues to the caller
  -> caller keeps editable state intact
```

## Implementation notes

- Keep validation cross-activity; do not move it into one activity tree.
- Jena helps graph-shaped checks but does not serve SQL clients.
- Apply is the only step that changes saved backend data.

## Testing notes

- Test blocking issue targets route to the owning activity surface.
- Test discard leaves saved state unchanged.
- Test apply produces command result and event updates.

## Use in specs

- [[ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena]]
- [[ApplicationShell/LeumitDB/02-flows/cross-activity/preview-apply-discard]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]

## Open gaps

- Exact issue target ids are finalized with validation backend DTOs.
