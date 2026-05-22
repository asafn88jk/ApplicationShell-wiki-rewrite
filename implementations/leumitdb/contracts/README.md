# Contracts

This directory is the repo-local contract boundary for LeumitDB. It mirrors the
ApplicationShell contract-pack discipline without selecting or installing
generation tooling in this packet.

The current generation decision is recorded in
`ai-docs/implementation-strategy/contract-generation-decision.md`.

## Layout

- `api/` holds frontend-facing OpenAPI entrypoints and route-level API contract
  files.
- `schemas/` holds JSON Schema files and other typed model schemas.
- `fixtures/` holds contract examples and validation fixtures.

Future contract packs may add pack-local folders such as `commands/`,
`persistence/`, `examples/`, `tests/`, `codegen/`, and `open-gaps.md` when a
specific boundary needs them. Only create folders that contain real contract
files.

Executable contract packs should use pack-local source artifacts such as:

- `contracts/<pack>/api/openapi.yaml`
- `contracts/<pack>/schemas/*.schema.json`
- `contracts/<pack>/commands/*.yaml`
- `contracts/<pack>/codegen/targets.yaml`

The initial frontend API pack path selected for later contract authoring is
`contracts/frontend-api/api/openapi.yaml`.

## Rules

- Source contract changes live here before generated bindings change.
- Contract behavior must be traceable to requirements, acceptance criteria, and
  tests before implementation relies on it.
- API files use OpenAPI `3.1.0` unless a consumer requires another version.
- JSON Schema files use draft `2020-12` unless a consumer requires another
  dialect.
- Machine-readable examples and fixtures must parse as JSON or strict YAML.
- Do not place generated TypeScript, Java, runtime code, build output, or
  handwritten product implementation in this directory.
- Generated outputs belong under `frontend/src/generated/**`,
  `backend/src/main/generated/java/**`, or
  `backend/src/test/generated/java/**`.
- Current codegen is documentation-only in this repo. Do not claim generated
  DTOs or API clients exist until a generator implementation writes them and a
  check mode compares regenerated output with checked-in files.
