---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Shell User Management Requirements

- REQ-shell-users-topbar-principal: TopBar uses `GET /api/semantic-shell/users/me` to decide whether the admin Manage users icon is visible.
- REQ-shell-users-admin-permission: User list, create, update, reset password, delete, and tab-list operations require `shell.users.manage` server-side.
- REQ-shell-users-password-write-only: Password values are request-only inputs and never appear in responses, logs, audit messages, panel output, or screenshots.
- REQ-shell-users-last-admin-safe: The service rejects any update/delete operation that would leave no administrator.
- REQ-shell-users-self-delete-safe: The service rejects current-principal self-delete unless a successor account-deletion spec allows it.
- REQ-shell-users-built-in-tab-stable: Built-in tab `shell.userManagement.users` is always first and cannot be hidden by product tabs.
- REQ-shell-users-product-tabs-isolated: Product user-management tabs fail independently and cannot break the built-in Users tab.

## Acceptance Criteria

- AC-shell-users-non-admin-rejected: Non-admin requests to admin endpoints return `SHELL_USER_NOT_ADMIN` or equivalent typed forbidden response.
- AC-shell-users-password-omitted: User responses and operation summaries contain no password or password-hash fields.
- AC-shell-users-dialogs-clear-password: Frontend create/reset dialogs clear password fields on close, success, and unmount.
- AC-shell-users-tab-isolation: A failing product tab shows tab-level error while Users remains usable.
