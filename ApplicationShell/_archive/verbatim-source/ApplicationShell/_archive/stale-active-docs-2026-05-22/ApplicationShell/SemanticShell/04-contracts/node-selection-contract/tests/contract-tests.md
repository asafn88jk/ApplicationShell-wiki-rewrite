---
id: node-selection-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md
testingDeps: []
---

# Node Selection Contract Pack Tests

## Exact schema checks

- `examples/selection-envelope.valid.json` must pass `schemas/selection-envelope.schema.json`.
- `examples/selection-envelope.invalid.json` must fail `schemas/selection-envelope.schema.json` because selection ids, secondary selection shape, and cause are invalid.
- `examples/node-class.valid.json` must pass `schemas/node-class.schema.json`.
- `examples/node-class.invalid.json` must fail `schemas/node-class.schema.json` because node kind, surface kind, binding id, label, and command identifiers are invalid.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/selection/selectionTypes.ts`
- `ApplicationShell/frontend/src/semantic-shell/selection/selectionStore.ts`
- `ApplicationShell/frontend/src/semantic-shell/explorer/NodeClassRegistry.ts`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/selection/selectionStore.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/explorer/NodeClassRegistry.test.ts`

## Required assertions

- Secondary selection clears when primary selection changes.
- Each editable node class resolves to exactly one surface binding.
- Selection envelopes do not carry backend write behavior.
