---
id: semantic-shell-editor-backend-provider-pack-tests
status: draft
kind: tests
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spec.md
testingDeps:
  - ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spec.md
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Backend Provider Pack Contract Tests

These tests are implementation-facing requirements for any backend that copies the Spring templates.

## Required tests

- TEST-editor-backend-completion-route-provider-id: `POST /api/semantic-shell/editor/completions/{providerId}` must call `request.withProviderId(providerId)` before invoking `EditorCompletionService.complete(...)`.
- TEST-editor-backend-completion-version-echo: completion responses must echo the request `documentVersion` and `providerId`.
- TEST-editor-backend-diagnostics-version-echo: diagnostics responses must echo the request `documentVersion` and `providerId`.
- TEST-editor-backend-hover-version-echo: hover responses must echo the request `documentVersion` and `providerId`.
- TEST-editor-backend-permission-filtering: unauthorized symbols, diagnostics, hover content, schemas, function names, class names, and file paths must not appear in responses.
- TEST-editor-backend-java-function-scanner-mixed-methods: classpath scanner tests must include a candidate class with both `@SemanticFunction` methods and ordinary unannotated helper methods; annotated methods are exported when permitted, while unannotated methods are skipped and must not make the scan fail.
- TEST-editor-backend-provider-unavailable-noop: disabled, missing, cancelled, or dependency-unavailable providers must return typed `status: unavailable` with an empty payload instead of an untyped exception.
- TEST-editor-backend-request-cancellation: when `requestId` cancellation is supported, `DELETE /api/semantic-shell/editor/requests/{requestId}` must be idempotent and must not leak whether unauthorized work exists.
- TEST-editor-backend-log-safety: logs may include request metadata but must not include full editor text, secrets, credentials, or permission-filtered symbol payloads.

## Suggested Spring slices

- Controller slice tests assert route shape, path `providerId` precedence, principal resolution, and unauthorized unavailable/no-op mapping.
- Service tests assert permission filtering before response serialization and stale-safe `documentVersion` echo behavior.
- Java function scanner tests assert mixed annotated/unannotated classes are accepted: unannotated methods are ignored before descriptor construction, and permission filtering still runs for annotated descriptors.
- Cancellation tests assert repeated cancellation calls return no content and do not fail when request work is already complete.

## Lightweight verification

Run from repository root:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/06-backend/editor-provider-pack --max-errors 120
find ApplicationShell/SemanticShell/06-backend/editor-provider-pack -type f | sort
```
