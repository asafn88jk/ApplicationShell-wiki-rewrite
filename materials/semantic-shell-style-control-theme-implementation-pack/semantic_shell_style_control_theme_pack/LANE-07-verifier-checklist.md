---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 07 — Verifier Checklist and Merge Decision

## Mission

Verify that the SemanticShell style/control/theme lane is implemented, enforceable, and safe for later product UI work.

## Dependencies

```text
Requires: LANE 01, LANE 02, LANE 03, LANE 04, LANE 05, LANE 06
```

## Allowed files

```text
ApplicationShell/plans/verification/semantic-shell-style-control-theme-verification.md
```

## Verification procedure

### Step 1 — inspect file placement

Verify that only allowed roots were touched:

```text
ApplicationShell/frontend/**
ApplicationShell/SemanticShell/05-frontend/**
ApplicationShell/SemanticShell/08-quality/**
ApplicationShell/LeumitDB/05-frontend/**
ApplicationShell/plans/**
```

Reject changes under:

```text
ApplicationShell/backend/**
ApplicationShell/LeumitDB/06-backend/**
docs/specs/**
ApplicationShell/_archive/**
materials/**
```

### Step 2 — run commands

Run:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend test
```

### Step 3 — verify style rules

The verifier must check:

```text
- raw Radix/shadcn imports appear only in `ApplicationShell/frontend/src/semantic-shell/ui/**` or explicit allowlist files;
- no LeumitDB file imports `.css`;
- no LeumitDB file creates or imports a ThemeProvider;
- no generated/custom surface imports raw fetch clients;
- no product source uses hard-coded repeated colors;
- no product source uses Tailwind arbitrary colors;
- no component bypasses shell Button/IconButton/Dialog/Table/Input/Select wrappers for routine UI;
- settings are opened through OverlayHost and are not explorer nodes;
- theme variables apply to AppShell, primitive wrappers, surface hosts, Panel, OverlayHost, CodeMirror, and graph host.
```

### Step 4 — verify runtime behavior

The verifier must confirm by tests or rendered fixture output:

```text
- ThemeProvider switches light/dark/system-resolved mode;
- density compact changes root attribute and control/table/tree heights;
- SettingsModal Theme tab renders first;
- SurfaceHostShell renders loading, empty, error, dirty, validation, and ready states;
- CodeSurfaceHost theme derives from CSS variables;
- GraphSurfaceHost styling derives from CSS variables and style hints;
- LeumitDB fixture screens render in light and dark modes without product-local theme code.
```

## Verification report format

Create `ApplicationShell/plans/verification/semantic-shell-style-control-theme-verification.md`:

```md
# Verification — SemanticShell Style Control Theme

## Result
PASS or REQUEST_CHANGES

## Repo head
<sha>

## Command results
<table>

## File placement audit
PASS/FAIL with notes

## Style-boundary audit
PASS/FAIL with notes

## Theme behavior audit
PASS/FAIL with notes

## Primitive wrapper audit
PASS/FAIL with notes

## Surface host audit
PASS/FAIL with notes

## LeumitDB adoption audit
PASS/FAIL with notes

## Required changes
- list exact blocking changes
```

## Pass criteria

```text
- Every command exits 0.
- Every style-boundary invalid fixture is detected by the style checker.
- Every valid fixture passes.
- No forbidden import appears in product or generated/custom surface code.
- Theme, primitive wrappers, and surface hosts are wired through SemanticShell only.
- Verification report result is PASS.
```

## Request-changes criteria

Return REQUEST_CHANGES when any condition holds:

```text
- frontend package does not run typecheck/lint/test;
- style-boundary lint is missing or not wired to package scripts;
- raw primitive package imports appear outside allowed wrappers;
- product theme provider exists;
- product CSS file/import exists without explicit allowlist;
- hard-coded repeated colors appear outside theme files;
- ThemeProvider does not propagate to surface hosts;
- SettingsModal theme tab is absent;
- LeumitDB fixture bypasses shell primitives.
```
