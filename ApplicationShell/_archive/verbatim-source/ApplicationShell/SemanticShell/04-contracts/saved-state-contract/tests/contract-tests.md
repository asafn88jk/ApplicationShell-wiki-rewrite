---
id: saved-state-contract-contract-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md
testingDeps:
  - JSON Schema validator with draft 2020-12 support
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Saved State Contract Pack Contract Tests

## Validation expectations

- valid-saved-state-payload.json passes saved-state-payload.schema.json
- invalid-saved-state-payload.json fails saved-state-payload.schema.json because title is required
- valid-saved-state-action.json passes saved-state-action.schema.json
- invalid-saved-state-action.json fails saved-state-action.schema.json because action is outside the declared enum

## Target generated files under test

- `generated/contracts/semantic-shell/saved-state-payload.ts`
- `generated/contracts/semantic-shell/saved-state-action.ts`
- `generated/contracts/semantic-shell/saved-state-actions.ts`

## Repeatable local syntax check

```bash
python3 -m json.tool <schema-or-example>.json >/dev/null
```

## Required implementation check

Generate the target files from the schemas/catalogs, then validate every example against its paired schema. Invalid examples must fail for the stated reason, not for malformed JSON.
