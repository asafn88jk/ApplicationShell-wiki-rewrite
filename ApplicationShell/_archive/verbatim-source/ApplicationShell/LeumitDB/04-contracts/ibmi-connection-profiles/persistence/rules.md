
# IBM i Connection Profile Persistence Rules

- Persist profiles per LeumitDB user with stable `id` and `owner_user_id` UUID fields.
- Enforce unique `(owner_user_id, name)` so two users may use the same profile name.
- Store IBM i password only as `ibmi_password_encrypted`; never store plaintext password.
- New `ibmi_password_encrypted` values use AES-256-GCM with a random 96-bit nonce and 128-bit tag.
- Ciphertext envelope format is `v1:<keyId>:<base64url(nonce)>:<base64url(ciphertextAndTag)>`.
- Encryption uses associated data containing `owner_user_id` and profile `id` so ciphertext cannot be moved across profiles without failing decrypt.
- The active encryption key is supplied by backend secret configuration as a 32-byte base64 value with a non-secret key id. Old keys may be configured for decrypt-only rotation; writes always use the active key.
- Keys are never stored in profile rows, API DTOs, operation events, or logs.
- Never map `ibmi_password_encrypted` into API response DTOs or frontend server-state cache.
- Do not add a custom port column. Runtime derives IBM i database host server port from `tls_enabled`:
  - `false` -> `8471`
  - `true` -> `9471`
- Delete and update checks must include `owner_user_id = current LeumitDB user id`.
- Deleting the active profile clears only that user's active runtime connection.
- Active runtime connection is server-side HTTP session/runtime state, not shared authoring data.
- Active state stores only `userId`, `connectionProfileId`, `connectionProfileName`, `connectedAt`, and `lastValidatedAt`; it never stores IBM i credentials, JDBC properties, or open JDBC connections.
- Avatica URL may select `connectionProfileName` at runtime; the resolver maps it to the current user's profile UUID before query execution.
