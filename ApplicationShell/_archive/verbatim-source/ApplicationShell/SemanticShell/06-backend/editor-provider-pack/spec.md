---
id: semantic-shell-editor-backend-provider-pack
status: draft
kind: backend-pack
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
  - ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md
testingDeps:
  - ApplicationShell/SemanticShell/06-backend/editor-provider-pack/tests/contract-tests.md
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# SemanticShell Backend Editor Provider Pack

This pack contains reusable Spring backend templates for SemanticShell editor providers. Client teams copy or adapt these templates into their own backend service and wire them to their own identity, authorization, document, catalog, validation, compiler, and language services.

## Boundary

SemanticShell defines the provider protocol and safe response shapes. Backend truth remains client-owned: documents, symbols, schemas, diagnostics, hovers, permissions, persistence, classpath scanners, and domain validation are not owned by SemanticShell core.

These templates are integration artifacts, not a standalone runtime. They show the controller/service seam that a client backend must own and harden.

## Provider endpoints

The templates expose provider-specific routes:

- `POST /api/semantic-shell/editor/completions/{providerId}`
- `POST /api/semantic-shell/editor/diagnostics/{providerId}`
- `POST /api/semantic-shell/editor/hovers/{providerId}`
- `DELETE /api/semantic-shell/editor/requests/{requestId}` when backend cancellation is supported

Every request carries `documentId`, `documentVersion`, `profileId`, `providerId`, `text`, provider-specific cursor/range fields, optional `requestId`, and opaque `context`. Responses echo `documentVersion`, `providerId`, and, when present, `requestId` so callers can ignore stale responses.

## Non-negotiable rules

- Clients integrate these templates into their backend; do not call SemanticShell core for product truth.
- Provider endpoints are version-aware: responses must echo the request document version and never claim to be current after validating an older document snapshot.
- Provider work is cancellable by `requestId` where the backend stack supports cancellation. Unsupported cancellation must be safe and idempotent.
- Provider results are permission-filtered before response serialization. Unauthorized symbols, diagnostics, hover text, class names, schemas, functions, snippets, and file paths must never be returned.
- Provider unavailable returns a typed unavailable/no-op result rather than throwing an untyped server error.
- Logs may include `requestId`, `documentId`, `providerId`, and `documentVersion`; logs must not include full document text, secrets, credential fields, or unauthorized symbol payloads.
- Backend truth remains client-owned and can be implemented with repositories, compilers, Calcite catalogs, Java classpath scanners, or fixtures behind the service interfaces.
- Java classpath scanners export only explicitly annotated `@SemanticFunction` methods. Candidate classes may contain ordinary unannotated helper methods; scanners must skip those helpers before descriptor construction instead of treating mixed classes as fatal.

## Failure behavior

| Condition | Required behavior |
|---|---|
| Provider missing or disabled | Return typed unavailable/no-op response with empty provider payload. |
| Caller unauthorized | Return an authorization failure before symbol lookup or return an empty permission-filtered result when policy prefers non-disclosure. |
| Stale document version | Return response with the requested `documentVersion`; frontend ignores it when no longer active. |
| Cancelled `requestId` | Stop work if possible and return typed cancelled/unavailable result if a response is still emitted. |
| Backend dependency unavailable | Return typed unavailable/no-op response and safe diagnostic metadata without secrets. |

## Artifact map

- `spring/EditorCompletionController.java.template`
- `spring/EditorCompletionService.java.template`
- `spring/EditorDiagnosticsController.java.template`
- `spring/EditorDiagnosticsService.java.template`
- `spring/EditorHoverController.java.template`
- `spring/EditorHoverService.java.template`
- `tests/contract-tests.md`

## Implementation notes

Controllers should only map HTTP requests, resolve the authenticated principal, set the path `providerId`, and delegate. Services own permission checks, request cancellation, backend truth lookup, unavailable/no-op mapping, and response construction.

Java function scanner implementations should filter candidate methods with `method.isAnnotationPresent(SemanticFunction.class)` before calling descriptor construction. This allows mixed utility classes with annotated exported functions and unannotated private or public helpers to scan normally while keeping export explicit.

The completion service interface intentionally matches the shared contract:

```java
public interface EditorCompletionService {
    EditorCompletionResponse complete(EditorCompletionRequest request, EditorProviderPrincipal principal);
}
```

The controller shape intentionally keeps provider identity in the route:

```java
@PostMapping("/api/semantic-shell/editor/completions/{providerId}")
public EditorCompletionResponse complete(@PathVariable String providerId, @RequestBody EditorCompletionRequest request) {
    return completionService.complete(request.withProviderId(providerId), principal());
}
```
