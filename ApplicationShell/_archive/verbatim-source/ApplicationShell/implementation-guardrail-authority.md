---
id: docs.implementation-guardrail-authority
status: source-active
kind: authority-map
owner: ApplicationShell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/implementation-guardrail-authority]]"
---

# Implementation Guardrail Authority

## Non-negotiable authority rule

`implementations/leumitdb` is the current executable implementation truth.

`ApplicationShell` is a specification/source-material tree. It does not contain the active frontend, backend, or codegen implementation roots.

Removed roots must not be cited as current implementation evidence:

- Removed current-proof path: `ApplicationShell/backend/**`
- Removed current-proof path: `ApplicationShell/frontend/**`
- Removed current-proof path: `ApplicationShell/codegen/**`
- Removed current-proof path: `ApplicationShell/tools/codegen/**`

When a document contradicts an implementation guardrail, the document is stale or unresolved unless a newer committed decision explicitly says the guardrail is wrong.

## Current proof commands

Use the implementation root for proof:

```bash
cd implementations/leumitdb
pnpm run check
pnpm run contracts:check
pnpm run contracts:release-gate
```

Do not embed mutable contract-pack counts in this authority note. For current counts, read the generated implementation dashboard:

- `implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md`

## Highest-authority implementation surfaces

| Area | Implementation source |
|---|---|
| Contract pack inventory and implementation status | `implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md` |
| Contract kernel scripts | `implementations/leumitdb/tools/contract-kernel/` |
| Command IDs and command reachability | `implementations/leumitdb/contracts/commands/` plus command-handler coverage checks |
| Frontend API contracts and generated TypeScript | `implementations/leumitdb/contracts/frontend-api/` and `implementations/leumitdb/frontend/src/generated/contracts/` |
| Frontend product UI | `implementations/leumitdb/frontend/` |
| Backend runtime | `implementations/leumitdb/backend/` |
| Semantic shell static guard | `implementations/leumitdb/tools/semantic-shell-guard/` |
| SHACL/Turtle validation | `implementations/leumitdb/backend/src/main/resources/shacl/` and implementation validators |

## Reconciliation rule

Active docs must not invent command IDs, backend endpoints, generated artifacts, ownership boundaries, or implementation status that current guardrails do not support.

Recovered docs may supply intent, UI behavior, domain behavior, and boundary corrections. They do not supply implementation proof by themselves.
