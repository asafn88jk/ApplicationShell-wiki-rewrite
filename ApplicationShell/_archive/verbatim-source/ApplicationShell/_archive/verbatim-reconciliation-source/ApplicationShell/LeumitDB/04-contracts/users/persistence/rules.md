
# User Persistence and Access Rules

- LeumitDB users authenticate with local `username` and `password` only.
- Store password as `password_hash`; never return hashes or plaintext passwords.
- New hashes use Spring Security BCrypt strength `12` and the `{bcrypt}` prefix.
- Legacy BCrypt hashes without a prefix may be verified and rewritten with the current `{bcrypt}` format after successful login or password reset; unsupported hash formats reject login.
- `enabled=false` blocks frontend login and Avatica login.
- `admin=true` is required to create, update, delete, or list users.
- `admin` does not create per-object access; authored LeumitDB data remains shared application data.
- Bootstrap admin creation is allowed only when `leumitdb_users` is empty and non-blank bootstrap username/password configuration is present; no default password is ever generated.
- Frontend sessions are server-side Spring Security HTTP sessions identified by `leumitdb_session`; disabling a user invalidates that user's frontend sessions and blocks Avatica login.
