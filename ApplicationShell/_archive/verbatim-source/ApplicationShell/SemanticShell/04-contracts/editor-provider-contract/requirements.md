---
id: semantic-shell-editor-provider-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
testingDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/contract-tests.md
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/traceability-tests.md
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests.md
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Editor Provider Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md]].

## Requirements

- REQ-editor-provider-request-correlation: Completion, diagnostics, and hover requests include `documentId`, `documentVersion`, `requestId`, `profileId`, `providerId`, `text`, and provider-specific position fields.
- REQ-editor-provider-response-correlation: Completion, diagnostics, and hover responses echo `requestId`, `documentVersion`, and `providerId` so SemanticShell can match responses to active editor state.
- REQ-editor-provider-stale-response: SemanticShell consumers ignore responses whose echoed `documentVersion` is older than the active document version.
- REQ-editor-provider-permission-filtering: Client backend packs filter completion, diagnostic, hover, SQL, Java, and Calcite descriptors for the current principal and session before returning provider results.
- REQ-editor-provider-noop-unavailable: An unavailable provider returns a typed no-op response with empty result payload and explanatory `reason` instead of throwing into SemanticShell core.
- REQ-editor-provider-opaque-context: Optional modules may add provider-specific request context only inside the opaque `context` object.
- REQ-editor-provider-diagnostics-envelope: Diagnostics responses carry an array of bounded editor diagnostic items with `from`, `to`, `severity`, and `message`.
- REQ-editor-provider-hover-envelope: Hover responses carry either a bounded hover item with `from`, `to`, and `content`, or `null` when no hover is available.
- REQ-editor-provider-calcite-java-functions: Calcite Java-function completion descriptors include SQL name, Java class, Java method, argument SQL types, return SQL type, deterministic flag, origin, and optional function-pack version id when supplied by a backend pack.
- REQ-editor-provider-core-boundary: SemanticShell core does not import product backend clients or product model ownership; provider adapters remain contribution or backend-pack integrations.

## Acceptance Criteria

- AC-editor-provider-valid-completion-request: `examples/valid-completion-request.json` validates against `schemas/completion-request.schema.json`.
- AC-editor-provider-valid-completion-response: `examples/valid-completion-response.json` validates against `schemas/completion-response.schema.json` and echoes request correlation fields.
- AC-editor-provider-valid-diagnostics-envelope: `examples/valid-diagnostics-request.json` and `examples/valid-diagnostics-response.json` validate against their paired schemas.
- AC-editor-provider-valid-hover-envelope: `examples/valid-hover-request.json` and `examples/valid-hover-response.json` validate against their paired schemas.
- AC-editor-provider-invalid-request-correlation: `examples/invalid-completion-request-missing-correlation.json` fails because `requestId` is required.
- AC-editor-provider-invalid-response-provider: `examples/invalid-completion-response-missing-provider.json` fails because `providerId` is required.
- AC-editor-provider-invalid-diagnostics-correlation: `examples/invalid-diagnostics-response-missing-correlation.json` fails because `requestId` is required.
- AC-editor-provider-noop-response: A provider unavailable case returns an empty result payload with `source: noop` or equivalent response reason instead of raising an exception across the shell boundary.
- AC-editor-provider-calcite-descriptor-boundary: Calcite custom Java functions appear only as provider completion descriptors from optional module or backend pack boundaries.
