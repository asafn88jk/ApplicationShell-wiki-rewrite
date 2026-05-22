# Graph Runtime Contract Tests

- Valid graph surface examples must match `schemas/graph-surface.schema.json`.
- Invalid graph surface examples must fail because required projection and graph identifiers are absent.
- Valid command candidate examples must match `schemas/graph-command-candidate.schema.json`.
- Runtime implementation tests must prove candidates are dispatched to backend commands before durable graph state changes.
