---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Shell User Management Contract Tests

- TEST-shell-users-schema-valid-examples: Validate all files under `examples/valid` against their owning schemas.
- TEST-shell-users-schema-invalid-examples: Validate all files under `examples/invalid` fail their owning schemas.
- TEST-shell-users-openapi-routes: Verify OpenAPI exposes `/users/me`, `/users`, `/users/{userId}`, `/users/{userId}/password`, and `/users/tabs` under `/api/semantic-shell`.
- TEST-shell-users-command-registry: Verify command registry contains shell-owned command IDs only and no product-owned `createUser`, `updateUser`, or `deleteUser` ids.
- TEST-shell-users-password-redaction: Verify responses and operation summaries have no password or password-hash fields.
