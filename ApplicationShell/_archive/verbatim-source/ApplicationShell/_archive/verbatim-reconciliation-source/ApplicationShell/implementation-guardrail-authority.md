---
title: Implementation guardrail authority
id: docs.implementation-guardrail-authority
kind: authority-map
status: active
date: 2026-05-22
tags:
  - contracts
  - guardrails
  - implementation-authority
---

# Implementation guardrail authority

## Non-negotiable authority rule

`[[implementations/leumitdb]]` is the only executable implementation truth right now.

`ApplicationShell` is a spec/source-material tree. It does not contain an active backend root, frontend root, or codegen root.

These roots were removed and must not be cited as current implementation evidence:

- `ApplicationShell/backend/**`
- `ApplicationShell/frontend/**`
- `ApplicationShell/codegen/**`
- `ApplicationShell/tools/codegen/**`

When a document contradicts an implementation guardrail, the document is stale unless a newer committed decision explicitly says the guardrail is wrong.

## Verification snapshot — 2026-05-22

Command run from `implementations/leumitdb`:

```bash
pnpm run contracts:check
```

Result: passed.

Observed enforced state:

- 9 contract packs scanned.
- 2 contract packs are `DONE`:
  - `contracts.leumitdb.commands`
  - `contracts.leumitdb.frontend-api`
- 7 contract packs are explicitly not done:
  - `contracts.leumitdb.api`
  - `contracts.leumitdb.avatica-runtime`
  - `contracts.leumitdb.fixtures`
  - `contracts.leumitdb.frontend-shell`
  - `contracts.leumitdb.l0-import`
  - `contracts.leumitdb.schemas`
  - `contracts.leumitdb.theme-shell`
- 46 canonical command ids parsed.
- Command registry drift: 0 missing canonical ids, 0 extra registry ids.
- Command handler coverage passed:
  - 46 canonical ids.
  - 27 frontend-exposed ids.
  - 60 backend handlers.
  - 2 explicit canonical rejectors.
  - 19 frontend reachability exceptions.
- Frontend API adapter exception manifest validation passed with 0 documented shadows detected.
- Generated contract artifacts are up to date.
- Contract implementation dashboard is up to date.
- SHACL contract validation passed for 1 Turtle file.

## Release truth

`contracts:check` passing is not release readiness.

Release readiness is:

```bash
cd implementations/leumitdb && pnpm run contracts:release-gate
```

That gate must pass before contract implementation can be called complete.

## Highest-authority implementation surfaces

| Area | Implementation source | Status/use |
|---|---|---|
| Contract pack inventory and DONE/NOT_DONE status | `[[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]]` | Highest authority for implementation completion. |
| Contract kernel scripts | `[[implementations/leumitdb/tools/contract-kernel]]` | Highest authority for static contract validation. |
| Command ids, command registry, command handler coverage | `[[implementations/leumitdb/contracts/commands]]` | Highest authority for command IDs and command reachability. |
| Frontend API contract and generated TypeScript | `[[implementations/leumitdb/contracts/frontend-api]]`, `[[implementations/leumitdb/frontend/src/generated/contracts]]` | Highest authority for current frontend API contract and generated artifacts. |
| Frontend shell/product UI | `[[implementations/leumitdb/frontend]]` | Only executable frontend root. |
| Backend runtime | `[[implementations/leumitdb/backend]]` | Only executable backend root. |
| Semantic shell static guard | `[[implementations/leumitdb/tools/semantic-shell-guard]]` | Highest authority for currently implemented shell policy linting. |
| SHACL / Turtle validation | `[[implementations/leumitdb/backend/src/main/resources/shacl/semantic-shapes.ttl]]` plus implementation validator | Highest authority for currently executable semantic validation guard. |

## Documentation reconciliation rule

Active docs must not invent command IDs, backend endpoints, generated artifacts, ownership boundaries, or readiness status that are not supported by the implementation guardrails above.

When reconciling older docs:

1. Check `[[implementations/leumitdb]]` first.
2. Check `[[ApplicationShell/documentation-merge-map.md]]` for ownership split.
3. Keep reusable shell behavior under `[[ApplicationShell/SemanticShell]]`.
4. Keep LeumitDB product/IBM i behavior under `[[ApplicationShell/LeumitDB]]`.
5. Move historical or fake plan/report claims to archive instead of updating implementation to match them.
6. Burn down NOT_DONE contract packs in the implementation repo; do not resurrect removed ApplicationShell implementation roots.
