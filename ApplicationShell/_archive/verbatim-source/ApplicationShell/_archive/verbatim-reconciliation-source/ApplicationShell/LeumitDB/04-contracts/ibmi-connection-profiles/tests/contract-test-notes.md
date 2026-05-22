
# IBM i Connection Profile Contract Test Notes

## Schema validation

- `CreateConnectionProfileRequest` accepts required profile fields and rejects unknown fields such as `port`.
- `UpdateConnectionProfileRequest` accepts one or more mutable fields and rejects empty `{}`.
- `ConnectionProfileView` rejects any password-bearing response.
- `ConnectProfileRequest` accepts only `{}` because owner and profile name come from session/path.

## API tests

- Create `PROD` for `asaf` returns `201` and `passwordSet: true` without password value.
- Creating second `PROD` for `asaf` returns duplicate-name error.
- Creating `PROD` for `mira` succeeds independently.
- `mira` cannot read, update, delete, test, or connect `asaf/PROD`.
- `POST /connection-profiles/{connectionProfileId}/test` opens and closes direct JT400 JDBC but does not set active runtime connection.
- `POST /connection-profiles/{connectionProfileId}/connect` sets active runtime connection only after JT400 open/verify succeeds.
- `POST /connection-profiles/disconnect` clears active runtime connection and returns no password data.

## E2E tests

- `connections-create-edit-delete-profile` follows the flow in [[ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles]].
- `connections-connect-active-runtime-profile` follows the flow in [[ApplicationShell/LeumitDB/02-flows/connections/connect]].
- UI never renders an IBM i password after save/test/connect.
- UI has no custom port input; it derives display text `8471`/`9471` from TLS.

## Traceability

- TEST-ibmi-connection-profiles-schema-examples: Validate valid create, update, connect, profile view, and active runtime examples; assert missing password, custom `port`, and password-bearing view examples fail. Covers REQ-ibmi-connection-profiles-ibmi-credentials-in-profile, REQ-ibmi-connection-profiles-password-never-returned, REQ-ibmi-connection-profiles-no-custom-port, AC-ibmi-connection-profiles-valid-examples-match-schemas, and AC-ibmi-connection-profiles-invalid-examples-fail-schemas.
- TEST-ibmi-connection-profiles-owner-scope: Create `PROD` for `asaf` and `mira`, then verify each user can only access and mutate their own profile. Covers REQ-ibmi-connection-profiles-owned-by-user, REQ-ibmi-connection-profiles-owner-scoped-operations, and AC-ibmi-connection-profiles-owner-isolation.
- TEST-ibmi-connection-profiles-runtime-state: Verify `testConnectionProfile` leaves active runtime state unchanged, `connectConnectionProfile` sets current user's active profile only after JT400 access succeeds, and disconnect clears it. Covers REQ-ibmi-connection-profiles-active-runtime-session, REQ-ibmi-connection-profiles-active-not-authoring-data, and AC-ibmi-connection-profiles-test-vs-connect.
- TEST-ibmi-connection-profiles-encryption-session-shape: Verify create/update store `v1:<keyId>:...` AES-GCM envelope ciphertext only, decrypt fails if moved across owner/profile ids, active state stores only allowed fields, and responses/logs omit plaintext, ciphertext, keys, JDBC properties, and session cookies. Covers REQ-ibmi-connection-profiles-encrypted-at-rest, REQ-ibmi-connection-profiles-key-config, REQ-ibmi-connection-profiles-active-state-shape, AC-ibmi-connection-profiles-encryption-fixed, and AC-ibmi-connection-profiles-session-fixed.
