---
id: command-validation-contract-contract-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md
testingDeps:
  - JSON Schema validator with draft 2020-12 support
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Command Validation Contract Pack Contract Tests

## Validation expectations

- valid-command-request.json passes command-request.schema.json
- invalid-command-request.json fails command-request.schema.json because commandId is required
- valid-command-result.json passes command-result.schema.json
- invalid-command-result.json fails command-result.schema.json because status and severity are outside declared enums

## Target generated files under test

- `generated/contracts/semantic-shell/command-request.ts`
- `generated/contracts/semantic-shell/command-result.ts`
- `generated/contracts/semantic-shell/validation-issue.ts`
- `generated/contracts/semantic-shell/command-kinds.ts`

## Repeatable local syntax check

```bash
python3 -m json.tool <schema-or-example>.json >/dev/null
```

## Required implementation check

Generate the target files from the schemas/catalogs, then validate every example against its paired schema. Invalid examples must fail for the stated reason, not for malformed JSON.
