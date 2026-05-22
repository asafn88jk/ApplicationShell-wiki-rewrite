# Schema Contracts

This directory is reserved for typed contract schemas.

## Rules

- Prefer JSON Schema draft `2020-12`.
- Name JSON Schema files as `<TypeName>.schema.json` for exported DTO or event
  shapes, or `<boundary-name>.schema.json` for envelope-level schemas.
- Schema names and filenames should stay stable because generated TypeScript and
  Java targets will derive from them.
- Request schemas may contain write-only secret inputs when the boundary
  requires them; response and view schemas must not expose secrets.
- Keep validation semantics in the schema or the owning contract pack, not in
  hidden runtime assumptions.
- Do not put generated DTOs, handwritten implementation classes, or build output
  in this directory.
