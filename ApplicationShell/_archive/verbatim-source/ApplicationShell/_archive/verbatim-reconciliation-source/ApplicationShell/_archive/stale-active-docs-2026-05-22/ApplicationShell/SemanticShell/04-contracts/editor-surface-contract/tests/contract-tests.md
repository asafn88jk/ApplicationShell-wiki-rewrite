---
id: editor-surface-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md
testingDeps: []
---

# Editor Surface Contract Pack Tests

## Exact schema checks

- `examples/generated-surface.valid.json` must pass `schemas/editor-surface-binding.schema.json`.
- `examples/generated-surface.invalid.json` must fail `schemas/editor-surface-binding.schema.json` because the id, surface kind, node kind list, loader kind, model template, and command change handling are invalid.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx`

## Required assertions

- Generated form, table, code, and graph bindings accept only registered surface kinds.
- Command-mode changes require both validation and apply command identifiers.
- UI binding targets inside surface templates use shell slots, not unmanaged panes.
