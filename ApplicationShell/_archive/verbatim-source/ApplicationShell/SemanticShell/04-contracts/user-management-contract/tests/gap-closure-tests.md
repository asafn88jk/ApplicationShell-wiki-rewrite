---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests]]"
---

# Gap Closure Tests

- TEST-shell-users-last-admin-safe: Attempting to remove or disable the final administrator returns `SHELL_USER_LAST_ADMIN`.
- TEST-shell-users-self-delete-blocked: Attempting to delete the current principal returns `SHELL_USER_SELF_DELETE_BLOCKED`.
- TEST-shell-users-non-admin-forbidden: Non-admin calls to user-management endpoints return `SHELL_USER_NOT_ADMIN`.
- TEST-shell-users-product-tab-isolation: A failing product access-matrix tab does not break the built-in Users tab.
