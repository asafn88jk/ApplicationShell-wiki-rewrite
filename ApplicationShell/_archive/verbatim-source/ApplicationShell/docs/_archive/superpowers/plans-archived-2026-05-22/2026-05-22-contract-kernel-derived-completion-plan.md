# Contract Kernel Derived Completion Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans. This derived plan exists because the parent meta-orchestrator plan is too broad to track truthfully without a machine-readable completion ledger. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Convert the parent Contract Kernel meta-orchestrator plan into a machine-audited completion pipeline with explicit DONE / NOT_DONE statuses and continue implementation until every unfinished area is either implemented or counted by a failing/visible gate.

**Architecture:** Add a small contract-status layer around existing contract packs. The layer reads `contracts/*/contract-pack.json`, validates source/evidence/generated paths, writes a dashboard, audits guardrail declarations, and provides a release-gate that can fail on `NOT_DONE` packs when intentionally invoked. This does not pretend all packs are implemented; it makes unfinished work countable and reviewable.

**Tech Stack:** Node ESM scripts, contract-pack manifests, pnpm scripts, Markdown evidence dashboard, existing contract-kernel validators, Semgrep/shell-policy/dependency-cruiser gates.

---

## Parent-plan completion vocabulary

- `DONE`: implementation exists and the gate proving it is wired into `pnpm run contracts:check`, `pnpm run lint`, or an explicitly named script.
- `NOT_DONE`: implementation is absent, incomplete, or not guarded by a machine check.
- `DEFERRED`: implementation is intentionally not in current scope and has a named reason in the pack manifest or dashboard.

Forbidden status words in this derived plan: partial, mostly, ish.

## Derived execution lanes

### Lane 1 — Completion ledger and plan truth

- [x] Create this derived completion plan at `ApplicationShell/docs/superpowers/plans/2026-05-22-contract-kernel-derived-completion-plan.md`.
- [ ] Add a generated dashboard at `implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md`.
- [ ] The dashboard must list every current repo-local contract pack and mark it `DONE`, `NOT_DONE`, or `DEFERRED`.
- [ ] The dashboard must list parent-plan missing surfaces that are not repo-local packs yet.
- [ ] The dashboard must list exact verification commands.

### Lane 2 — Contract kernel script surface

- [ ] Add `tools/contract-kernel/pack-inventory.mjs`.
- [ ] Add `tools/contract-kernel/guardrail-audit.mjs`.
- [ ] Add `tools/contract-kernel/release-gate.mjs`.
- [ ] Add tests covering inventory, guardrail audit, and release gate behavior.
- [ ] Add package scripts: `contracts:inventory`, `contracts:guardrails`, `contracts:release-gate`.

### Lane 3 — Enforced DONE packs

- [ ] Mark `contracts.leumitdb.frontend-api` as `DONE` only if generated TS, zero adapter DTO shadows, stale check, and evidence exist.
- [ ] Mark `contracts.leumitdb.commands` as `DONE` only if strict inventory drift, handler coverage, frontend reachability manifest validation, and evidence exist.
- [ ] Keep all other current packs `NOT_DONE` unless their manifest proves source validation, generated/adopted outputs where needed, guardrails, and evidence.

### Lane 4 — Parent-plan NOT_DONE enumeration

- [ ] Enumerate missing generic Contract Kernel scripts from the parent plan.
- [ ] Enumerate missing SemanticShell generated frontend bindings.
- [ ] Enumerate missing generated Java DTO/registry bindings.
- [ ] Enumerate missing per-pack ArchUnit coverage.
- [ ] Enumerate missing SHACL validator / candidate graph promotion / multi-graph semantic validation.
- [ ] Enumerate remaining 19 frontend command reachability exceptions.

### Lane 5 — Verification

- [ ] Run `pnpm run contracts:inventory`.
- [ ] Run `pnpm run contracts:guardrails`.
- [ ] Run `pnpm run contracts:check`.
- [ ] Run `pnpm run test:contract-guards`.
- [ ] Run `pnpm run lint`.
- [ ] Record exact command output summary in this plan.

---

## Current execution log

- [x] Derived plan created.

---

## Execution update — status infrastructure completed (2026-05-22)

### Lane 1 — Completion ledger and plan truth

- [x] Added generated dashboard at `implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md`.
- [x] Dashboard lists every current repo-local contract pack and marks it `DONE`, `NOT_DONE`, or `DEFERRED`.
- [x] Dashboard lists parent-plan missing surfaces that are not repo-local `DONE` packs yet.
- [x] Dashboard lists exact verification commands.

### Lane 2 — Contract kernel script surface

- [x] Added `tools/contract-kernel/pack-inventory.mjs`.
- [x] Added `tools/contract-kernel/guardrail-audit.mjs`.
- [x] Added `tools/contract-kernel/release-gate.mjs`.
- [x] Added `tools/contract-kernel/validate.mjs`.
- [x] Added `tools/contract-kernel/generate.mjs`.
- [x] Added `tools/contract-kernel/check-generated.mjs`.
- [x] Added `tools/contract-kernel/validate-shacl.mjs`.
- [x] Added `tools/contract-kernel/generate-docs.mjs`.
- [x] Added tests covering inventory, guardrail audit, release gate behavior, and package script wiring.
- [x] Added package scripts: `contracts:inventory`, `contracts:validate`, `contracts:generate`, `contracts:check-generated`, `contracts:guardrails`, `contracts:docs:check`, `contracts:shacl:check`, `contracts:command-inventory:check`, `contracts:release-gate`.

### Lane 3 — Enforced DONE packs

- [x] `contracts.leumitdb.frontend-api` is marked `DONE` by dashboard because generated TS, zero adapter DTO shadows, stale check, guardrails, and evidence exist.
- [x] `contracts.leumitdb.commands` is marked `DONE` by dashboard because strict inventory drift, handler coverage, frontend reachability manifest validation, guardrails, and evidence exist.
- [x] All other current packs remain `NOT_DONE`; no pack is promoted with vague evidence.

### Lane 4 — Parent-plan NOT_DONE enumeration

- [x] Dashboard enumerates missing generic Contract Kernel script/model surfaces still not `DONE`.
- [x] Dashboard enumerates missing SemanticShell generated frontend bindings.
- [x] Dashboard enumerates missing generated Java DTO/registry bindings.
- [x] Dashboard enumerates missing per-pack ArchUnit coverage.
- [x] Dashboard enumerates missing SHACL / candidate graph / multi-graph semantic validation work.
- [x] Dashboard enumerates all 19 frontend command reachability exceptions by command id.

### Lane 5 — Verification evidence

- [x] `cd implementations/leumitdb && pnpm run contracts:inventory` — writes dashboard; reports 2 DONE, 7 NOT_DONE, 0 DEFERRED, 9 total.
- [x] `cd implementations/leumitdb && pnpm run contracts:guardrails` — passes; 9 packs scanned plus handler coverage and zero frontend DTO shadows.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` — passes full contract validation/check-generated/docs/SHACL chain.
- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` — 34/34 tests pass.
- [x] `cd implementations/leumitdb && pnpm run lint` — ESLint, shell policy, dependency-cruiser, Semgrep, semantic-shell guard pass.
- [x] `cd implementations/leumitdb && pnpm run contracts:release-gate` — intentionally fails with 60 NOT_DONE items. This is the hard release bar, not part of `contracts:check`.

## Current machine truth after this execution

- DONE repo-local packs: 2
  - `contracts.leumitdb.commands`
  - `contracts.leumitdb.frontend-api`
- NOT_DONE repo-local packs: 7
  - `contracts.leumitdb.api`
  - `contracts.leumitdb.avatica-runtime`
  - `contracts.leumitdb.fixtures`
  - `contracts.leumitdb.frontend-shell`
  - `contracts.leumitdb.l0-import`
  - `contracts.leumitdb.schemas`
  - `contracts.leumitdb.theme-shell`
- Release gate: NOT_DONE, with 60 exact blockers recorded by `pnpm run contracts:release-gate`.

---

## Execution update — model dialect and release gate tightened (2026-05-22)

- [x] Added `tools/contract-kernel/model-dialect.mjs`.
- [x] Added `tools/contract-kernel/model-dialect.test.mjs`.
- [x] Added `contracts:model-dialect:check` and wired it into `contracts:validate`.
- [x] Removed model-dialect from the parent-plan NOT_DONE list after implementing the scanner/gate.
- [x] Re-ran dashboard generation; parent-plan NOT_DONE count dropped by one.

### Verification evidence after model-dialect addition

- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` — 35/35 tests pass.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` — passes inventory, validate, guardrails, generated checks, docs check, and SHACL check.
- [x] `cd implementations/leumitdb && pnpm run lint` — passes frontend lint, shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [x] `cd implementations/leumitdb && pnpm run contracts:release-gate` — intentionally fails with 59 NOT_DONE items.

## Current machine truth after model-dialect addition

- DONE repo-local packs: 2
  - `contracts.leumitdb.commands`
  - `contracts.leumitdb.frontend-api`
- NOT_DONE repo-local packs: 7
  - `contracts.leumitdb.api`
  - `contracts.leumitdb.avatica-runtime`
  - `contracts.leumitdb.fixtures`
  - `contracts.leumitdb.frontend-shell`
  - `contracts.leumitdb.l0-import`
  - `contracts.leumitdb.schemas`
  - `contracts.leumitdb.theme-shell`
- Release gate: NOT_DONE, with 59 exact blockers recorded by `pnpm run contracts:release-gate`.
