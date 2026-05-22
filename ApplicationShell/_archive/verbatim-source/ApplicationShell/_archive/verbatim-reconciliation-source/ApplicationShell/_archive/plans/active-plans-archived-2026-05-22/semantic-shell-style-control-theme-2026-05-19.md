---
id: semantic-shell-style-control-theme-2026-05-19
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/theme-system.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
testingDeps:
  - ApplicationShell/frontend package installed
---

# SemanticShell Style Control Theme Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Create the first runnable SemanticShell frontend slice with shell-owned theme, UI wrappers, stable test selectors, and style-boundary checks.

**Architecture:** SemanticShell owns the shell frame, theme provider, settings modal, primitive wrappers, surface host shell, style variables, and test selector vocabulary. LeumitDB consumes these APIs and does not create theme providers, global CSS, raw primitive imports, or shell frame regions. The material pack under `materials/semantic-shell-style-control-theme-implementation-pack` is input only; this plan is the sanitized execution source.

**Tech Stack:** Vite, React, TypeScript, Vitest, Testing Library, ESLint, CSS variables, custom style-boundary checker, later Playwright scripted tests.

---

## Sanitized decisions

- [x] SD1. Do not mutate `materials/**`; keep it as received input.
- [x] SD2. Use “CSS variables”, “style variables”, or “theme variables”; avoid styling-word drift in spec bodies.
- [x] SD3. Do not add `class-variance-authority`; use small local variant maps plus `clsx`/`tailwind-merge` only if needed.
- [x] SD4. Compact density is accepted for IDE-like screens and must be recorded in theme specs.
- [x] SD5. SettingsModal contains Theme settings only in this pass; no generic product settings registry implementation.
- [x] SD6. Stable `data-testid` selectors are part of shell UI contracts for later scripted Playwright tests.
- [x] SD7. Blocking editor issues use editor-top banner or operation dialog, not toast proliferation.
- [x] SD8. Product fixtures are component/style fixtures only; they are not no-mock E2E substitutes.

## Lane A — Plan and spec alignment

Owner: main thread with review subagent.

- [x] A1. Create this sanitized plan in `ApplicationShell/plans/semantic-shell-style-control-theme-2026-05-19.md`.
- [x] A2. Add or update SemanticShell frontend specs for style system, UI primitive API, theme system, settings modal, and test selectors.
- [x] A3. Add curated resource notes only when source material is needed by implementation; no verbatim material dumps.
- [x] A4. Update quality specs to point at executable style-boundary checks.
- [x] A5. Keep forbidden UI roots and product boundary rules explicit.

## Lane B — Frontend package scaffold

Owner: frontend worker/main integration.

- [x] B1. Create `ApplicationShell/frontend/package.json` with `dev`, `build`, `typecheck`, `lint`, `lint:style-boundaries`, and `test` scripts.
- [x] B2. Create Vite, TypeScript, ESLint, Vitest, and Testing Library setup files.
- [x] B3. Create `src/main.tsx`, `src/App.tsx`, and a shell-owned `AppShell` skeleton.
- [x] B4. Keep `src/styles/globals.css` as the only global CSS entry and `src/semantic-shell/theme/theme.css` as the only theme CSS file.
- [x] B5. Add generated-contract placeholder roots.

## Lane C — Theme and settings

Owner: theme worker/main integration.

- [x] C1. Implement `ThemeProvider`, `useTheme`, `useSurfaceTheme`, and `themeStorage`.
- [x] C2. Implement light/dark/system mode and regular/compact density.
- [x] C3. Apply `data-theme` and `data-density` to the app root.
- [x] C4. Implement `SettingsModal` with first/only Theme tab for this pass.
- [x] C5. Add tests for mode switching, density switching, storage roundtrip, and settings render.

## Lane D — UI wrappers and selectors

Owner: controls worker/main integration.

- [x] D1. Implement first-pass shell wrappers: Button, IconButton, Toolbar, Dialog, AlertDialog, Input, Select, Checkbox, Switch, Tabs, Progress, Table, Tree, SplitPane, Tooltip, Separator.
- [x] D2. Export wrappers through `src/semantic-shell/ui/index.ts`.
- [x] D3. Implement `testIds.ts` with stable shell selectors and helper naming rules.
- [x] D4. Add `data-testid` to shell frame regions, settings modal, theme controls, and primitive-critical elements.
- [x] D5. Add tests proving key selectors exist.

## Lane E — Surface host style shell

Owner: surface worker/main integration.

- [x] E1. Create product-neutral surface host types.
- [x] E2. Create `SurfaceHostShell` with loading, empty, unsupported, error, ready, dirty, command bar, issue banner, and body slots.
- [x] E3. Create minimal Form/Table/Code/Graph surface hosts that consume shell theme/wrappers and emit secondary selection callbacks.
- [x] E4. Keep Code and Graph host package internals behind host boundaries; no product-owned host lifecycle.
- [x] E5. Add tests for host states and selector stability.

## Lane F — Style-boundary enforcement

Owner: tooling worker/main integration.

- [x] F1. Implement `scripts/validate-style-boundaries.mjs` and `scripts/style-boundary-rules.json`.
- [x] F2. Add valid and invalid fixture files for each enforced boundary.
- [x] F3. Enforce: no raw primitive imports outside wrappers; no product ThemeProvider; no product/global CSS import; no direct fetch in surfaces; no shell layout imports in product; no product modal/toast host; no repeated hard-coded colors outside theme files.
- [x] F4. Document rules in `ApplicationShell/SemanticShell/08-quality/style-enforcement.md`.
- [x] F5. Wire `lint:style-boundaries` into package scripts.

## Lane G — LeumitDB style adoption fixture

Owner: product fixture worker/main integration.

- [x] G1. Create minimal LeumitDB contribution fixture using shell wrappers and surface hosts.
- [x] G2. Add status-to-shell-variant mapping without local theme provider or CSS.
- [x] G3. Add tests that LeumitDB fixture renders in light/dark/compact through SemanticShell only.
- [x] G4. Update LeumitDB theme usage and UI description specs to cite shell variables/selectors.

## Lane H — Verification

Owner: main thread.

- [x] H1. Run ApplicationShell JSON parse.
- [x] H2. Run resource/contract validators.
- [x] H3. Run `pnpm --dir ApplicationShell/frontend install` if lockfile is absent or package changed.
- [x] H4. Run frontend `typecheck`, `lint`, `lint:style-boundaries`, and `test`.
- [x] H5. Run `git diff --check -- ApplicationShell`.
- [x] H6. Update this plan checkboxes and summarize adopted/deferred items.

## Deferred from material pack

- [x] DP1. No broad settings contribution registry.
- [x] DP2. No command menu implementation.
- [x] DP3. No product-local visual system.
- [x] DP4. No full Playwright E2E suite in this pass; this pass only creates stable selectors for later scripted tests.
- [x] DP5. No full graph/editor implementation beyond host styling and boundary contracts.
