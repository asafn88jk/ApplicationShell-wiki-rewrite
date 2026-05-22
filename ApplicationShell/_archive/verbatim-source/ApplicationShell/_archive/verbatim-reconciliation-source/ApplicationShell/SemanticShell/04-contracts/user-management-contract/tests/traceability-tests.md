# Traceability Tests

| Requirement | Acceptance criteria | Tests |
|---|---|---|
| REQ-shell-users-admin-permission | AC-shell-users-non-admin-rejected | TEST-shell-users-non-admin-forbidden |
| REQ-shell-users-password-write-only | AC-shell-users-password-omitted | TEST-shell-users-password-redaction |
| REQ-shell-users-last-admin-safe | AC-shell-users-admin-gate-enforced | TEST-shell-users-last-admin-safe |
| REQ-shell-users-self-delete-safe | AC-shell-users-admin-gate-enforced | TEST-shell-users-self-delete-blocked |
| REQ-shell-users-product-tabs-isolated | AC-shell-users-tab-isolation | TEST-shell-users-product-tab-isolation |
