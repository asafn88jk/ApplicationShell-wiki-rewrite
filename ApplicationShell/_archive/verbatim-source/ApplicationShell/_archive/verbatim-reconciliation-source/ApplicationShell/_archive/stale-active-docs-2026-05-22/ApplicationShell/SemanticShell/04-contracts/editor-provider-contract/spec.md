---
id: semantic-shell-editor-provider-contract
status: draft
kind: contract
contractKind: schema
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
  - ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/CompletionProviderRegistry.test.ts
---

# Editor Provider Contract

SemanticShell editor providers are reusable backend/frontend integration contracts for completions, diagnostics, hovers, protected-range checks, and command-backed editor operations.

## Boundary

SemanticShell core owns the provider request lifecycle and UI rendering. Client backends own truth, permissions, persistence, validation, symbol catalogs, classpath scanning, Calcite context, and execution.

## Rules

- Requests include `documentId`, `documentVersion`, `requestId`, `profileId`, `providerId`, `cursorOffset`, full or excerpted `text`, and opaque `context`.
- Responses echo `requestId`, `documentVersion`, and `providerId` so stale responses can be ignored. All async provider responses must echo the request correlation supplied by SemanticShell core.
- Providers must filter symbols by principal/session/permission before returning them.
- Provider unavailable is a typed no-op result, not an exception.
- SemanticShell core must never import product backend clients or product model truth.
- Optional modules may define provider-specific context under the opaque `context` field.

## Artifacts

- Requirements: [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/requirements.md]]
- Schemas:
  - `schemas/completion-request.schema.json`
  - `schemas/completion-response.schema.json`
  - `schemas/diagnostic.schema.json`
  - `schemas/diagnostics-request.schema.json`
  - `schemas/diagnostics-response.schema.json`
  - `schemas/hover.schema.json`
  - `schemas/hover-request.schema.json`
  - `schemas/hover-response.schema.json`
- Valid examples:
  - `examples/valid-completion-request.json`
  - `examples/valid-completion-response.json`
  - `examples/valid-diagnostics-request.json`
  - `examples/valid-diagnostics-response.json`
  - `examples/valid-hover-request.json`
  - `examples/valid-hover-response.json`
- Invalid examples:
  - `examples/invalid-completion-request-missing-correlation.json`
  - `examples/invalid-completion-response-missing-provider.json`
  - `examples/invalid-diagnostics-response-missing-correlation.json`
- Tests:
  - [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/contract-tests.md]]
  - [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/traceability-tests.md]]
  - [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests.md]]
- Codegen targets: [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/codegen/target-files.md]]
- Open gaps: [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/open-gaps.md]]

## Calcite custom Java functions

Calcite modules may expose custom functions authored in Java and present on the backend classpath. The backend pack must publish only permission-filtered descriptors with SQL name, Java class, method, argument SQL types, return SQL type, deterministic flag, origin, and optional function-pack version id. SemanticShell core treats them as generic completion options from an optional module.

## Envelope and item schemas

Item schemas define reusable payloads: `diagnostic.schema.json` and `hover.schema.json`. Provider envelope schemas define async request/response correlation: `completion-*`, `diagnostics-*`, and `hover-*`. Every async response envelope echoes `requestId`, `documentVersion`, and `providerId` from the corresponding request so SemanticShell bridges can reject stale data.
