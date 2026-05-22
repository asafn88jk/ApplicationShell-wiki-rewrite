---
id: appshell-full-implementation-meta-orchestration-2026-05-20
status: active
kind: implementation-plan-pack
owner: ApplicationShell
readiness: packet-ready
implementationDeps:
  - ApplicationShell/tools/validate-product-readiness.py
  - ApplicationShell/tools/readiness-report.py
testingDeps:
  - ApplicationShell/frontend/package.json
  - ApplicationShell/backend/pom.xml
---

# ApplicationShell Full Implementation Recovery Plan Pack

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` or equivalent orchestrator/worker delegation. Every plan below uses checkbox syntax for durable tracking.

**Goal:** Implement the missing ApplicationShell product paths called out in the 2026-05-20 scan: auth/session, real API adapters, generated contracts, backend runtimes, product journeys, and visual readiness evidence.

**Architecture:** A meta feature branch integrates independent feature branches. Each plan owns a disjoint primary write scope and exposes explicit integration seams. Orchestrator agents may spawn workers per lane, but must not modify files outside the lane manifest without recording an amendment in this plan file.

**Tech Stack:** React, TypeScript, Vite, Vitest, Java/Spring Boot, Maven, Node codegen scripts, Playwright-compatible E2E harness where package dependencies are added by the visual/E2E plan.

---

## Branch topology

- [x] Meta branch exists: `meta/full-implementation-2026-05-20`.
- [x] Plan branch exists: `feat/full-impl-auth-session`.
- [x] Plan branch exists: `feat/full-impl-activity-api`.
- [x] Plan branch exists: `feat/full-impl-codegen-contracts`.
- [x] Plan branch exists: `feat/full-impl-backend-runtime`.
- [x] Plan branch exists: `feat/full-impl-product-e2e-visual`.
- [x] All feature branches are based on the meta branch commit containing this plan pack.
- [x] Each feature branch has a linked worktree under `/home/anahum/.config/superpowers/worktrees/appshell/`.
- [x] Finished feature branches are merged into the meta branch only after plan-local verification and reconciler review.

## Integration order

1. `feat/full-impl-codegen-contracts` — unblocks typed imports and generated-root readiness.
2. `feat/full-impl-backend-runtime` — exposes real API behavior and service state.
3. `feat/full-impl-auth-session` — gates product shell behind session state.
4. `feat/full-impl-activity-api` — wires all product activities and adapters.
5. `feat/full-impl-product-e2e-visual` — proves user journeys and visual readiness.

Parallel work is allowed because branch/worktree scopes are isolated. Merge order above resolves dependencies.

## Global acceptance criteria

- [x] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` reports 0 issues.
- [x] `python3 ApplicationShell/tools/readiness-report.py --root ApplicationShell --strict-product-readiness --implementation-root ApplicationShell` exits 0.
- [x] `cd ApplicationShell/frontend && pnpm typecheck && pnpm lint && pnpm test && pnpm codegen:check` pass.
- [x] `mvn -f ApplicationShell/backend/pom.xml test` passes.
- [x] `ApplicationShell/frontend/src/generated/contracts/leumitdb` and `ApplicationShell/frontend/src/generated/contracts/semantic-shell` contain real generated `.ts` files, not only `.gitkeep`.
- [x] `ApplicationShell/frontend/src/api/auth.ts`, `users.ts`, and `connectionProfiles.ts` exist and are consumed by product code/tests.
- [x] Authenticated product journeys cover login, logout, user admin, connections, metadata catalog, virtual databases, and editor surface entry.
- [x] `ApplicationShell/ai-docs/product-readiness/screenshot-review.md` records 1440px and 1920px visual review evidence.

## Reconciler workflow

- [ ] Before merging a feature branch, run `git diff --stat meta/full-implementation-2026-05-20...<branch>` and confirm write scope matches its plan.
- [ ] Run the feature branch's required verification commands.
- [ ] Review for no invented requirements beyond existing ApplicationShell specs and this plan pack.
- [ ] Merge with `git merge --no-ff <branch>` from the meta worktree.
- [ ] Resolve conflicts in favor of real product behavior over fixture/stub behavior.
- [ ] After every merge, rerun targeted affected tests.
- [ ] After all merges, run the global acceptance criteria.

## Meta-orchestrator integration report — 2026-05-20

Merged feature branches into `meta/full-implementation-2026-05-20`:

- [x] `feat/full-impl-codegen-contracts` -> merge commit `aaac0fd`; feature commit `9cea4bc`.
- [x] `feat/full-impl-backend-runtime` -> merge commit `1368d23`; feature commit `bea43db`.
- [x] `feat/full-impl-activity-api` -> merge commit `d1fc174`; feature commit `64ae7af`.
- [x] `feat/full-impl-auth-session` -> merge commit `003722b`; feature commit `c51de8d`.
- [x] `feat/full-impl-product-e2e-visual` -> merge commit `115f3ba`; feature commit `ad87fb0`.
- [x] Integrated reconciler fix commit `9eb614c` aligned E2E expectations, current-user accessibility, ready API status text, and screenshot-review evidence after all branches were merged.

Final verification evidence:

- [x] `cd ApplicationShell/frontend && pnpm codegen:check && pnpm typecheck && pnpm lint && pnpm test && pnpm test:e2e` passed.
- [x] `mvn -f ApplicationShell/backend/pom.xml test -q` passed.
- [x] `python3 ApplicationShell/tools/validate-generated-files-manifests.py --root ApplicationShell` passed with 0 issues.
- [x] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell --format text` reported 0 product-readiness issues.
- [x] `python3 ApplicationShell/tools/readiness-report.py --root ApplicationShell --strict-product-readiness --implementation-root ApplicationShell --limit 10` reported 0 product-readiness issues and exited 0.
