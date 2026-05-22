---
id: semantic-shell
status: draft
kind: index
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# SemanticShell

SemanticShell is a generic frontend/backend workbench platform.

## Readiness

Current bundle readiness: `structured`, with selected contract packs at `contracted` or better. Do not treat the whole bundle as `cold-ready`.

Before deriving work:

1. Read [[ApplicationShell/spec-system#Readiness Standard]].
2. Read the relevant flow or architecture note.
3. Read the consumed contract pack `spec.md`, `requirements.md`, `tests/`, and open gaps.
4. Read local resource notes linked by the spec.
5. Create or use one packet based on [[ApplicationShell/spec-system#Cold Execution Packet Template]].

Cold execution is allowed only for a narrow slice whose packet lists owned files, forbidden files, fixtures, commands, acceptance checks, and accepted non-blocking findings.

It provides:

- shell frame
- workbench runtime
- runtime registries
- typed event bus
- state management model
- generic editor surface hosts
- contribution-driven editor surface bindings
- command runtime
- backend validation pattern
- handoff and proposal review flow
- provider adapter boundary
- central theme and settings modal
- shared UI primitives
- theme contract
- UI binding contract
- manual save/restore

It does not contain product-specific behavior.


## Core Specs

- [[ApplicationShell/SemanticShell/03-architecture/app-shell-platform.md]]
- [[ApplicationShell/SemanticShell/04-contracts/contract-kernel.md]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime.md]]
- [[ApplicationShell/SemanticShell/05-frontend/frontend-shell.md]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-platform.md]]
- [[ApplicationShell/SemanticShell/08-quality/docs-and-telemetry.md]]
- [[ApplicationShell/SemanticShell/08-quality/e2e-and-automation-workbench.md]]


- [[ApplicationShell/SemanticShell/03-architecture/state-management.md]]
- [[ApplicationShell/SemanticShell/03-architecture/event-bus.md]]
- [[ApplicationShell/SemanticShell/03-architecture/runtime-registries.md]]
- [[ApplicationShell/SemanticShell/04-contracts/state-management-contract.md]]
- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract.md]]
- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md]]

- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md]]
- [[ApplicationShell/SemanticShell/04-contracts/theme-contract.md]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-primitives.md]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-binding.md]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md]]
- [[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md]]

## Diagrams

- [[ApplicationShell/SemanticShell/05-frontend/excalidraw-primitives.md]]
- [[ApplicationShell/SemanticShell/diagrams/excalidraw/shell-ui-primitives.excalidraw]]
