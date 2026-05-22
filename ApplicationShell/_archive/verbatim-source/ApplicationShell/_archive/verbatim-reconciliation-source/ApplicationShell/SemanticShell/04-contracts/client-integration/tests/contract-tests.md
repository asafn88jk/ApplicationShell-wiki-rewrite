# Client Integration Contract Tests

- Valid client adapter examples must match `schemas/client-command-adapter.schema.json`.
- Invalid client adapter examples must fail because command and model ids are absent and correlation is not required.
- Runtime client tests must prove cancellation and typed error mapping before external client support is accepted.
