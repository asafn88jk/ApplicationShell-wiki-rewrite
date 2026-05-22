---
id: appshell-index
status: draft
kind: index
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
testingDeps: []
---

# ApplicationShell

ApplicationShell contains two complementary spec bundles.

## Readiness

Read [[ApplicationShell/spec-system#Readiness Standard]] before deriving implementation work.

Current readiness snapshot:

- ApplicationShell as a whole is `structured`, not `cold-ready`.
- Contract packs are mixed; inspect each pack `spec.md`, `requirements.md`, `tests/`, and open gaps before implementation.
- No cold execution starts from a bundle README alone. Use [[ApplicationShell/spec-system#Cold Execution Packet Template]] for one narrow slice.
- A slice cannot graduate to `cold-ready` while P0 gaps remain or while non-strict validator findings are unhandled.

## Bundles

- `SemanticShell/` — generic shell, editor surfaces, command runtime, handoff flow, backend validation, provider boundary, and manual save/restore.
- `LeumitDB/` — first product that uses SemanticShell: virtual database server with authoring and management frontend.

## Reading order

Read [[ApplicationShell/SemanticShell/README]] first, then [[ApplicationShell/LeumitDB/README]].

Each bundle follows:

1. Product intent, boundaries, and readiness note
2. User/system flows
3. Architecture boundaries
4. Contracts required by flows, including open gaps
5. Frontend behavior
6. Backend behavior
7. Adapters/providers
8. Quality checks and validator status
9. Decisions

## Spec system

- [[ApplicationShell/spec-system]] defines required spec structure, metadata, implementation detail structure, and projection rules.
- [[ApplicationShell/implementation-detail-map]] tracks the first implementation-bearing threads and source-material extraction map.
