---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# SemanticShell Style, Controls, Theme, and UI-Boundary Implementation Pack

## Purpose

Create the implementation plan that turns the current SemanticShell frontend verdict into executable lanes. The target outcome is a runnable frontend scaffold with one shell-owned style system, one shell-owned primitive wrapper layer, one ThemeProvider, one SettingsModal theme tab, one style-boundary lint gate, and no product-local theme or unmanaged CSS practices.

This pack is designed for parallel agents. Each lane is an independent Markdown execution artifact with strict dependencies and handoff outputs.

## Current repo baseline

Current review baseline:

```text
repo: asafn88jk/appshell
branch reviewed: master
head reviewed: 4c14242e433854a03ffd3824ca98773b53cc28c2
```

Relevant current specs already present:

```text
ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
ApplicationShell/SemanticShell/04-contracts/theme-contract.md
ApplicationShell/SemanticShell/05-frontend/theme-system.md
ApplicationShell/SemanticShell/05-frontend/settings-modal.md
ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md
ApplicationShell/SemanticShell/08-quality/required-checks.md
ApplicationShell/frontend/README.md
ApplicationShell/codegen/README.md
ApplicationShell/tools/codegen/README.md
```

## Verdict being implemented

The current specs have the correct architecture:

- SemanticShell owns UI primitives.
- shadcn/Radix are hidden behind local shell wrappers.
- UI bindings are data contracts, not arbitrary React ownership.
- Theme is shell-owned state exposed as CSS variables.
- Theme UI lives in SettingsModal through OverlayHost.
- Product code consumes variants, CSS variables, and graph style hints.
- Generated/custom surfaces do not import raw primitive packages, product theme files, raw fetch clients, shell layout internals, or direct stores.

The missing implementation layer:

- executable frontend package;
- exact primitive wrapper files and prop APIs;
- exact Tailwind/global CSS/theme file wiring;
- exact token table for light/dark/compact regular density;
- exact lint/style-boundary checks;
- component tests proving propagation and boundary failures.

## Agent lanes

| Lane | Artifact | Owner | Depends on | Output |
|---|---|---|---|---|
| 00 | `LANE-00-index-and-gates.md` | Coordinator | none | common constraints and merge gate |
| 01 | `LANE-01-frontend-style-root-scaffold.md` | Frontend scaffold worker | 00 | runnable frontend package and style roots |
| 02 | `LANE-02-theme-provider-settings-tokens.md` | Theme worker | 01 | ThemeProvider, CSS variable table, SettingsModal theme UI |
| 03 | `LANE-03-shell-primitive-wrappers.md` | Controls worker | 01, 02 | shell-owned primitive wrapper set |
| 04 | `LANE-04-style-boundary-enforcement.md` | Tooling worker | 01, 02, 03 | lint and style-boundary gates |
| 05 | `LANE-05-surface-host-style-integration.md` | Surface worker | 01, 02, 03 | SurfaceHostShell and host styling integration |
| 06 | `LANE-06-leumitdb-style-adoption-fixture.md` | Product fixture worker | 01, 02, 03, 05 | LeumitDB fixture contribution proving style usage |
| 07 | `LANE-07-verifier-checklist.md` | Verifier | 01-06 | verification report and merge decision |

## Global constraints

All lanes must preserve these constraints:

```text
1. SemanticShell code must remain product-neutral.
2. LeumitDB code must not create a second shell frame, second ThemeProvider, or new shell regions.
3. Raw Radix/shadcn imports are allowed only inside SemanticShell primitive wrapper files and explicitly allowed low-level shell adapters.
4. Product code does not import product-local theme files.
5. Product code does not import global CSS.
6. Product code does not use raw fetch clients from surfaces or custom render adapters.
7. Generated/custom surfaces dispatch backend-changing actions only through declared commands.
8. Style values flow through theme CSS variables, primitive variants, surface host props, and graph style hints.
9. Repeated hard-coded colors are forbidden outside the theme token table.
10. Tailwind arbitrary color values are forbidden outside the shell theme implementation.
```

## Global file ownership

Allowed roots for this whole pack:

```text
ApplicationShell/frontend/**
ApplicationShell/SemanticShell/05-frontend/style-system.md
ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md
ApplicationShell/SemanticShell/05-frontend/resources/tailwind/**
ApplicationShell/SemanticShell/05-frontend/resources/theme/**
ApplicationShell/SemanticShell/08-quality/style-enforcement.md
ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md
ApplicationShell/SemanticShell/08-quality/required-checks.md
ApplicationShell/LeumitDB/05-frontend/theme-usage.md
ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md
ApplicationShell/plans/semantic-shell-style-control-theme-20260519.md
```

Forbidden roots:

```text
docs/specs/**
ApplicationShell/_archive/**
ApplicationShell/LeumitDB/06-backend/**
ApplicationShell/backend/**
materials/**
```

## Global commands

Run after each lane that touches docs:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
```

Run after lane 01 creates the executable frontend package:

```bash
pnpm --dir ApplicationShell/frontend install
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
```

Run after lane 04 creates style-boundary tooling:

```bash
pnpm --dir ApplicationShell/frontend lint:style-boundaries
```

## Final acceptance

The pack is accepted only when all conditions hold:

```text
- frontend package commands exist and run;
- ThemeProvider propagates light, dark, and system-resolved modes;
- SettingsModal exposes the Theme tab from OverlayHost;
- shell primitive wrappers exist and are imported by SemanticShell and LeumitDB code;
- raw Radix/shadcn imports outside allowed wrappers fail lint;
- product-local ThemeProvider fails lint;
- product-local global CSS import fails lint;
- hard-coded repeated colors outside theme files fail lint;
- LeumitDB fixture screens render through SemanticShell controls and theme variables;
- surface hosts consume ThemeProvider and shell primitives;
- verifier produces `ApplicationShell/plans/verification/semantic-shell-style-control-theme-verification.md`.
```

## Execution order

Use this order:

```text
01 -> 02 -> 03 -> 04 -> 05 -> 06 -> 07
```

Parallel execution allowed:

```text
02 and 03 may start after 01 creates package roots.
04 may start after 03 creates primitive wrapper locations.
05 may start after 02 and 03 expose theme and primitives.
06 starts only after 05 has working surface shell integration.
```
