---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 00 — Coordinator Gates and Shared Rules

## Mission

Coordinate all SemanticShell style/control/theme lanes and keep the implementation from drifting into local CSS, raw primitive imports, unmanaged product themes, or one-off UI practices.

## Inputs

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
```

## Output files

```text
ApplicationShell/plans/semantic-shell-style-control-theme-20260519.md
ApplicationShell/plans/verification/semantic-shell-style-control-theme-verification.md
```

## Required plan record

Create `ApplicationShell/plans/semantic-shell-style-control-theme-20260519.md` with:

```text
- reviewed repo head;
- lane list;
- dependency graph;
- allowed roots;
- forbidden roots;
- global commands;
- global acceptance criteria;
- verification report path.
```

## Shared implementation rules

```text
- SemanticShell owns shell UI primitives, ThemeProvider, settings modal, CSS variables, surface hosts, command bars, context menus, overlays, and Panel hosts.
- Product contributions consume shell services and wrappers.
- Product contributions do not own shell frame layout.
- Product contributions do not define product theme providers.
- Product contributions do not import raw primitive packages.
- Product contributions do not import global CSS.
- Product render adapters use constrained props and may emit secondary selections, command requests, and declared surface changes only.
```

## Merge gate

A lane can be merged into the integration branch only after:

```text
1. Every touched spec file keeps required frontmatter.
2. Every new doc link resolves under ApplicationShell.
3. Every code file compiles under `pnpm --dir ApplicationShell/frontend typecheck` once lane 01 is complete.
4. Every test file runs under `pnpm --dir ApplicationShell/frontend test` once lane 01 is complete.
5. Every style-boundary rule added by lane 04 is demonstrated by one valid fixture and one invalid fixture.
```

## Commands

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
```

## Acceptance

```text
- The plan file exists.
- The verification report path is reserved.
- All lane artifacts reference this lane as coordinator gate.
- No lane writes outside its allowed roots.
```
