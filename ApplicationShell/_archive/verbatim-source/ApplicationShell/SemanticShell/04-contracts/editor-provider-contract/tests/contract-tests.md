---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Editor Provider Contract Tests

- TEST-editor-provider-valid-completion-request validates `examples/valid-completion-request.json` against `schemas/completion-request.schema.json`.
- TEST-editor-provider-valid-completion-response validates `examples/valid-completion-response.json` against `schemas/completion-response.schema.json`.
- TEST-editor-provider-stale-version requires consumers to ignore responses whose `documentVersion` is older than the active document version.
- TEST-editor-provider-noop requires unavailable providers to return empty `options` with `source: noop` semantics instead of throwing.

- Validate `examples/valid-diagnostics-request.json` against `schemas/diagnostics-request.schema.json`.
- Validate `examples/valid-diagnostics-response.json` against `schemas/diagnostics-response.schema.json` and assert `requestId` echoes the request.
- Validate `examples/valid-hover-request.json` against `schemas/hover-request.schema.json`.
- Validate `examples/valid-hover-response.json` against `schemas/hover-response.schema.json` and assert `requestId` echoes the request.
