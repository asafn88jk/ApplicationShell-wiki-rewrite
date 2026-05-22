---
id: state-management-contract-contract-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md
testingDeps:
  - JSON Schema validator with draft 2020-12 support
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# State Management Contract Pack Contract Tests

## Validation expectations

- valid-state-snapshot.json passes state-snapshot.schema.json
- invalid-state-snapshot.json fails state-snapshot.schema.json because primarySelection and secondarySelection are required and overlay kind is outside the enum
- valid-state-patch.json passes state-patch.schema.json
- invalid-state-patch.json fails state-patch.schema.json because unknownStateField is not a declared patch field

## Target generated files under test

- `generated/contracts/semantic-shell/shell-state.ts`
- `generated/contracts/semantic-shell/state-patch.ts`
- `generated/contracts/semantic-shell/server-state-key.ts`

## Repeatable local syntax check

```bash
python3 -m json.tool <schema-or-example>.json >/dev/null
```

## Required implementation check

Generate the target files from the schemas/catalogs, then validate every example against its paired schema. Invalid examples must fail for the stated reason, not for malformed JSON.
