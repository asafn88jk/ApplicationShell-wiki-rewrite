---
id: event-bus-contract-contract-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md
testingDeps:
  - JSON Schema validator with draft 2020-12 support
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Event Bus Contract Pack Contract Tests

## Validation expectations

- valid-shell-event.json passes shell-event.schema.json
- invalid-shell-event.json fails shell-event.schema.json because the toast payload is missing message and timestamp is not date-time

## Target generated files under test

- `generated/contracts/semantic-shell/shell-event.ts`
- `generated/contracts/semantic-shell/shell-event-map.ts`
- `generated/contracts/semantic-shell/event-types.ts`

## Repeatable local syntax check

```bash
python3 -m json.tool <schema-or-example>.json >/dev/null
```

## Required implementation check

Generate the target files from the schemas/catalogs, then validate every example against its paired schema. Invalid examples must fail for the stated reason, not for malformed JSON.
