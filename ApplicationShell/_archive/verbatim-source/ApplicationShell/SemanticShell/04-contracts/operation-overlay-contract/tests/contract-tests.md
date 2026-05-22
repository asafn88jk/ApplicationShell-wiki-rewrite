---
id: operation-overlay-contract-contract-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md
testingDeps:
  - JSON Schema validator with draft 2020-12 support
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Operation Overlay Contract Pack Contract Tests

## Validation expectations

- valid-operation-overlay-request.json passes operation-overlay-request.schema.json
- invalid-operation-overlay-request.json fails operation-overlay-request.schema.json because mode, closePolicy, and allowedElements are outside declared enums and title is required
- valid-operation-overlay-event.json passes operation-overlay-event.schema.json
- invalid-operation-overlay-event.json fails operation-overlay-event.schema.json because log level is outside the declared enum

## Target generated files under test

- `generated/contracts/semantic-shell/operation-overlay-request.ts`
- `generated/contracts/semantic-shell/operation-overlay-state.ts`
- `generated/contracts/semantic-shell/operation-overlay-event.ts`
- `generated/contracts/semantic-shell/operation-progress.ts`
- `generated/contracts/semantic-shell/operation-log-entry.ts`
- `generated/contracts/semantic-shell/operation-dialog-action.ts`

## Repeatable local syntax check

```bash
python3 -m json.tool <schema-or-example>.json >/dev/null
```

## Required implementation check

Generate the target files from the schemas/catalogs, then validate every example against its paired schema. Invalid examples must fail for the stated reason, not for malformed JSON.
