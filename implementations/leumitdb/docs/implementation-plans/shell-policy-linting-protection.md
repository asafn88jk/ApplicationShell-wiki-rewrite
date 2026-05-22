# Implementation Plan and Completion Record: Shell Policy Linting Protection

**Target repo:** `implementations/leumitdb`
**Plan owner:** Meta-orchestrator + subagents
**Source review:** `fbk-code-review-2026-05-21-1304.md`
**Created:** 2026-05-21
**Implementation status:** Implemented as a mandatory local gate; current product code intentionally fails the gate until remediation removes the known violations.

## 1. Mission

Create mechanical protection against the exact shell-policy failures found in the failed LeumitDB implementation. The protection must not depend on Playwright/e2e, browser rendering, or manually reading screenshots. It must run from the command line and block normal local/CI verification.

The gate protects against these classes of failures:

- incomplete SemanticShell theme ownership;
- missing Settings appearance controls;
- raw product colors and token fallbacks;
- dynamic `data-testid` values;
- missing command selectors;
- product raw controls/tables bypassing shell primitives;
- raw third-party UI/icon imports outside approved seams;
- user-management standalone placement and forbidden v1 DTO/model fields;
- workbench layout drift from the IDE visual contract.

## 2. Subagent execution record

| Agent | Role | Output used |
|---|---|---|
| Plato | Tooling/integration explorer | Recommended root Node checker, no extra dependencies, `lint`/`check:frontend` integration. |
| Sagan | Taxonomy explorer | Produced blocking taxonomy IDs, severities, detection strategies, allowlists, remediation mapping. |
| Carson | Plan worker | Created initial plan skeleton under this path; main agent expanded it and implemented the code. |

## 3. Dependency decision

No new third-party dependency is required for the first hard gate.

Rationale:

- The policy spans TSX, CSS, imports, path boundaries, and specific product contract strings.
- A small Node checker using `node:fs/promises`, `node:path`, and `node:test` is sufficient for deterministic detection.
- Avoiding AST/parser dependencies keeps the gate runnable even when frontend dependency installation is broken.
- If future rules require semantic TypeScript AST analysis, add it later behind the same `check:shell-policy` command.

## 4. Files created/changed

| File | Type | Purpose |
|---|---|---|
| `docs/implementation-plans/shell-policy-linting-protection.md` | plan/report | This implementation plan, taxonomy, and completion record. |
| `tools/policy-check/checker.mjs` | implementation | Dependency-free static policy checker. |
| `tools/policy-check/run.mjs` | CLI | Human/CI entrypoint with actionable `file:line RULE severity message` output. |
| `tools/policy-check/policy-check.test.mjs` | tests | Node test suite proving each enforced policy class fails on controlled fixtures. |
| `package.json` | scripts | Wires policy gate into `lint`, `check:frontend`, and dedicated validation commands. |

## 5. Implemented taxonomy

| Rule ID | Severity | Implemented protection | Notes |
|---|---:|---|---|
| `THEME-001` | critical | `ThemeProvider.tsx` must contain full appearance contract fields and `semantic-shell.appearance.v1`. | Detects missing `accent`, font sizes, reduced motion, high contrast, persistence key. |
| `THEME-002` | high | `ThemeProvider.tsx` must write required runtime attributes or dataset fields. | Detects missing `data-accent`, `data-reduced-motion`, `data-high-contrast-borders`, etc. |
| `THEME-003` | high | Raw colors/rgba/hsl/raw fallbacks are forbidden unless an explicit policy exception exists. | Covers CSS and TS/TSX under `frontend/src`, excluding tests/generated. |
| `SETTINGS-001` | high | Settings modal must expose all required Appearance controls and avoid hand-rolled dialog markup. | Detects missing labels and `role="dialog"` without shell `Dialog`. |
| `SELECTOR-001` | high | `data-testid` must be static; dynamic identity cannot be embedded in test IDs. | Catches JSX expression test IDs and known dynamic prefixes. |
| `SELECTOR-002` | high | Commandable controls with `data-command-id`/`commandId` need `data-testid="shell.command.button"`. | Enforces command selector contract. |
| `PRIM-001` | high | Raw Radix/headless/lucide/editor imports are allowed only in approved shell seams. | Allows Radix only in primitives, ReactFlow in graph host/adapters, CodeMirror in editor surfaces/platform. |
| `CONTROL-001` | high | Product/app/contribution surfaces cannot use native controls such as raw `<table>`. | Forces shell primitives/surface hosts for product controls. |
| `USERMGMT-001` | high | Standalone `user-admin.activity` / `user-admin.root` / `User Admin` activity placement is forbidden. | Enforces Management activity/current-user-menu placement direction. |
| `USERMGMT-002` | high | User-management v1 forbidden fields are blocked: `displayName`, `roles`, user `status`. | Enforces `{ id, username, enabled, admin }` frontend shape unless contracts change. |
| `LAYOUT-001` | medium | `frontend/src/styles.css` must encode required IDE visual contract sizing. | Checks shell 100vw/100vh, explorer/secondary/panel clamps, editor min width. |

## 6. Exception policy

Inline exceptions are deliberately strict and must be temporary, owned, and justified:

```txt
shell-policy-allow RULE-ID owner=<owner> expires=<YYYY-MM-DD> reason=<non-empty-token>
```

Rules:

- [x] exception must reference the exact rule ID;
- [x] exception must include `owner=`;
- [x] exception must include `expires=`;
- [x] expired exceptions are ignored;
- [x] exception applies only to the current or immediately following line;
- [x] product code should not receive exceptions except under an approved spec/contract change.

## 7. Script wiring / mandatory gate

Implemented root `package.json` scripts:

```json
{
  "lint:frontend": "pnpm --filter @leumitdb/frontend lint",
  "test:policy": "node --test tools/policy-check/policy-check.test.mjs",
  "check:shell-policy": "node tools/policy-check/run.mjs",
  "validate:shell-policy": "pnpm run test:policy && pnpm run check:shell-policy",
  "lint": "pnpm run lint:frontend && pnpm run check:shell-policy",
  "check:frontend": "pnpm --filter @leumitdb/frontend typecheck && pnpm run lint && pnpm --filter @leumitdb/frontend test && pnpm --filter @leumitdb/frontend build"
}
```

This makes the policy mandatory because:

- [x] `pnpm run lint` now includes shell policy linting;
- [x] `pnpm run check:frontend` now uses `pnpm run lint`, so policy linting is included there;
- [x] root `pnpm run check` already calls `check:frontend`, so the mandatory repo check transitively includes shell policy;
- [x] `pnpm run validate:shell-policy` runs both policy unit tests and the actual repo scan.

## 8. TDD record

- [x] RED: Added `tools/policy-check/policy-check.test.mjs` before implementing the checker.
- [x] RED verification: `node --test tools/policy-check/policy-check.test.mjs` failed because `checker.mjs` was missing.
- [x] GREEN: Implemented `tools/policy-check/checker.mjs` and `tools/policy-check/run.mjs`.
- [x] GREEN verification: policy unit tests pass.
- [x] GATE verification: actual repo scan fails on known policy violations, proving the gate catches the current bad implementation.

## 9. Acceptance criteria

- [x] AC1: A persisted plan exists in markdown with subagent roles, waves, taxonomy, file manifest, acceptance criteria, and verification commands.
- [x] AC2: The checker runs without browser/e2e and without extra third-party parser dependencies.
- [x] AC3: The checker has unit tests for dynamic selectors, command selectors, raw colors, import boundaries, product raw controls, user-management drift, and theme/settings contract drift.
- [x] AC4: Policy check is wired into `lint` and therefore into `check:frontend` / root `check`.
- [x] AC5: The actual current repo fails `check:shell-policy` because known violations still exist.
- [x] AC6: Failure output includes file, line, rule ID, severity, and actionable message.
- [x] AC7: No new dependency is required; dependency decision is documented.

## 10. Verification commands

Expected now:

```bash
node --test tools/policy-check/policy-check.test.mjs
pnpm run test:policy
pnpm run check:shell-policy   # expected to FAIL until product remediation completes
pnpm run lint                 # expected to FAIL because it includes check:shell-policy
```

Full required verification after product remediation:

```bash
pnpm install --frozen-lockfile
pnpm run validate:shell-policy
pnpm run lint
pnpm run typecheck
pnpm run test
pnpm run contracts:check
mvn -f backend/pom.xml test
pnpm run check
```

## 11. Remediation implications

The gate intentionally converts the previous review findings into a blocking failure surface. The next implementation pass must either:

1. remediate code to satisfy these rules, or
2. explicitly change the source specs/contracts and update the policy checker in the same reviewed packet.

No future shell UI implementation should be considered implementation-ready while `pnpm run check:shell-policy` fails.

## 12. Actual verification log from implementation pass

| Command | Result | Interpretation |
|---|---:|---|
| `pnpm install --frozen-lockfile` | PASS | Lockfile stayed frozen; declared Radix dependency is now installed/linked in local `node_modules`. |
| `pnpm run test:policy` | PASS | 7/7 policy-check unit tests pass. |
| `pnpm run typecheck` | PASS | Frontend TypeScript now resolves declared dependencies after install. |
| `pnpm run test` | PASS | 18 frontend test files, 66 tests passed. |
| `pnpm run contracts:check` | PASS | Generated frontend contracts are up to date. |
| `pnpm run check:shell-policy` | FAIL EXPECTED | 192 existing violations detected in current product code. |
| `pnpm run lint` | FAIL EXPECTED | Frontend ESLint completes, then mandatory `check:shell-policy` blocks the repo on the 192 known violations. |

The expected failures prove the new mandatory gate is live. They are not failures of the policy implementation; they are the existing implementation violations now being blocked mechanically.
