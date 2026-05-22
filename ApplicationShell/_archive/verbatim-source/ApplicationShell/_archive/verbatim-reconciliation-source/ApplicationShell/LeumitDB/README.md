---
id: leumitdb
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# LeumitDB

LeumitDB is the first product built on SemanticShell.

## Readiness

Current bundle readiness: `structured`, not `cold-ready`. Product contracts, backend specs, and no-mock E2E checks still need slice-by-slice gap review.

Before deriving work:

1. Read [[ApplicationShell/spec-system#Readiness Standard]].
2. Read [[ApplicationShell/SemanticShell/README]] for reusable shell boundaries.
3. Read the relevant LeumitDB flow, architecture, frontend, or backend note.
4. Read consumed contract packs, including `requirements.md`, `tests/`, and open gaps.
5. Create or use one packet based on [[ApplicationShell/spec-system#Cold Execution Packet Template]].

Cold execution is blocked for any slice with P0 gaps, missing fixtures, unclear generated/manual file boundaries, or unhandled non-strict validator findings.

It provides:

- virtual database server
- authoring and management frontend
- IBM i metadata catalog
- Calcite schema generation
- Avatica server exposure
- product permissions model
- admin-only function pack authoring
- concrete workbench contribution
- concrete editor surface bindings
- concrete handoff contracts
- concrete provider adapter use

LeumitDB consumes SemanticShell. It does not fork shell layout, editor hosts, command runtime, validation pattern, handoff runtime, or manual save/restore.

## E2E And UI

- [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md]]
- [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]]


## VDB / Calcite Package

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db.md]]

## State And Events

- [[ApplicationShell/LeumitDB/03-architecture/state-management.md]]
- [[ApplicationShell/LeumitDB/03-architecture/event-bus-usage.md]]
- [[ApplicationShell/LeumitDB/04-contracts/state-and-events.md]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays.md]]


## UI Binding And Theme

- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings.md]]
- [[ApplicationShell/LeumitDB/05-frontend/theme-usage.md]]
- [[ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks.md]]


## Activity Model

- [[ApplicationShell/LeumitDB/05-frontend/current-activity-model.md]]

## Activity Layouts

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md]]

## Function Packs

- [[ApplicationShell/LeumitDB/04-contracts/function-packs.md]]
- [[ApplicationShell/LeumitDB/06-backend/function-packs/spec.md]]
- [[ApplicationShell/LeumitDB/02-flows/function-packs/admin-author-function-pack.md]]

## Diagram Primitives

LeumitDB activity diagrams should reuse:

- [[ApplicationShell/SemanticShell/05-frontend/excalidraw-primitives.md]]
- [[ApplicationShell/SemanticShell/diagrams/excalidraw/shell-ui-primitives.excalidraw]]
