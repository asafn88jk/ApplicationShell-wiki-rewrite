# Shell User Management Contract Tests

Required test coverage:

- Validate all valid examples against their owning schemas.
- Validate invalid examples fail their owning schemas.
- Verify non-admin requests to admin endpoints fail server-side.
- Verify user responses never contain password or password hash fields.
- Verify last administrator removal is rejected.
- Verify current-principal self-delete is rejected.
- Verify product tab endpoint failure does not break built-in Users tab rendering.
- Verify generated or handwritten clients target `/api/semantic-shell/users`, not product `/api/leumitdb/users` admin CRUD.
