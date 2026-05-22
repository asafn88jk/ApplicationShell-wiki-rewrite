---
id: ui-binding-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md
testingDeps: []
---

# UI Binding Contract Pack Tests

## Exact schema checks

- `examples/ui-binding.valid.json` must pass `schemas/ui-binding.schema.json`.
- `examples/ui-binding.invalid.json` must fail `schemas/ui-binding.schema.json` because owner, target kind, primitive, id, and command identifier constraints are invalid.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/ui/*`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx`

## Required assertions

- Bindings target shell regions, surface slots, panel tabs, secondary content, or overlays only.
- Backend-changing primitives reference command identifiers.
- State expressions are symbolic names and not arbitrary frontend code.
