# Security and Admin Boundaries

## Credential rules

- IBM i passwords are user-owned secrets.
- VDBs never store IBM i passwords.
- Public VDB execution uses the executing user's connection UUID.
- Connection display names never cross the API boundary as runtime identifiers.

## Authoring guards

- VDB modification requires owner/admin.
- L0 default modification requires admin.
- L0 model drop requires admin.
- Function-pack authoring requires admin.
- Avatica DDL mutation is disabled for normal client sessions.
- Draft DDL endpoints enforce owner/admin.

## Java function guards

- Java source authoring is admin-only.
- Compilation uses bounded classpath.
- Blocked packages are rejected by policy diagnostics.
- Function runtime uses versioned classloader per function-pack version.
- Function-pack updates do not mutate active VDB runtimes in place.

## Avatica guards

- Every Avatica request authenticates a JETv3 user.
- Every connection opening checks VDB use permission.
- Every source binding UUID is checked against authenticated user ownership.
- Every Avatica session pins VDB version, function-pack versions, L0 versions, and source bindings.
- Expired sessions are closed by runtime manager.

## Audit events

Record events for:

- connection create/update/delete.
- L0 create/clone/publish/drop.
- VDB create/edit/validate/apply/delete.
- function pack edit/compile/publish/retire.
- Avatica session open/close.
- failed permission checks.
- failed source binding checks.
