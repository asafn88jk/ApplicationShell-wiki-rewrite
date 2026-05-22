---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 04 — Style Boundary Enforcement and Lint Gates

## Mission

Create executable lint/style gates that prevent local CSS drift, raw primitive imports outside wrappers, product ThemeProvider creation, direct backend mutation from surfaces, and unmanaged UI style practices.

## Dependencies

```text
Requires: LANE 01, LANE 02, LANE 03
Unblocks: LANE 05, LANE 06, LANE 07
```

## Allowed files

```text
ApplicationShell/frontend/eslint.config.js
ApplicationShell/frontend/scripts/validate-style-boundaries.mjs
ApplicationShell/frontend/scripts/style-boundary-rules.json
ApplicationShell/frontend/src/test/style-boundary-fixtures/valid/**
ApplicationShell/frontend/src/test/style-boundary-fixtures/invalid/**
ApplicationShell/frontend/src/test/style-boundary-fixtures/README.md
ApplicationShell/SemanticShell/08-quality/style-enforcement.md
ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md
ApplicationShell/SemanticShell/08-quality/required-checks.md
```

## Required enforcement rules

Implement the following checks in `scripts/validate-style-boundaries.mjs`:

```text
no-raw-radix-outside-ui-wrappers
no-raw-shadcn-outside-ui-wrappers
no-product-theme-provider
no-product-css-global-import
no-hardcoded-repeated-colors-outside-theme
no-tailwind-arbitrary-color-outside-theme
no-undeclared-command-button-marker
no-direct-fetch-in-surface
no-shell-layout-import-in-contribution
no-product-modal-toast-host
```

The checker must scan these source roots:

```text
ApplicationShell/frontend/src/semantic-shell
ApplicationShell/frontend/src/leumitdb
ApplicationShell/frontend/src/generated
```

## Import allowlist

Allow raw Radix/shadcn imports only in:

```text
ApplicationShell/frontend/src/semantic-shell/ui/**
ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.tsx only when it imports from shell ui wrappers, not raw packages
```

No LeumitDB file may import:

```text
@radix-ui/*
cmdk
class-variance-authority
semantic-shell/components/AppShell
semantic-shell/components/ExplorerPane
semantic-shell/components/EditorArea
semantic-shell/state/shellStore
semantic-shell/theme/ThemeProvider
*.css
```

LeumitDB may import:

```text
semantic-shell/ui/*
semantic-shell/contributions/*
semantic-shell/commands/*
semantic-shell/surfaces/* public adapter types
semantic-shell/theme/useSurfaceTheme
```

## CSS file policy

Allowed CSS files:

```text
ApplicationShell/frontend/src/styles/globals.css
ApplicationShell/frontend/src/semantic-shell/theme/theme.css
```

Additional CSS files are blocked unless `style-boundary-rules.json` lists an explicit path and reason.

## Hard-coded color policy

Block these outside theme files:

```text
#[0-9a-fA-F]{3,8}
rgb(
rgba(
hsl(
hsla(
text-red-
bg-red-
border-red-
text-blue-
bg-blue-
border-blue-
```

Allow semantic utility classes only when they map to shell variables:

```text
bg-background
text-foreground
border-border
bg-surface
text-surface-foreground
bg-panel
text-panel-foreground
bg-primary
text-primary-foreground
bg-destructive
text-destructive-foreground
```

## Required fixtures

Create valid and invalid fixture files proving each rule.

```text
valid/shell-ui-wrapper-raw-radix.tsx
valid/leumitdb-uses-shell-button.tsx
valid/graph-adapter-uses-style-hints.tsx
invalid/leumitdb-raw-radix-import.tsx
invalid/leumitdb-theme-provider.tsx
invalid/product-global-css-import.tsx
invalid/surface-direct-fetch.tsx
invalid/hardcoded-color.tsx
invalid/arbitrary-tailwind-color.tsx
invalid/shell-layout-import.tsx
invalid/product-toast-host.tsx
```

## Commands

```bash
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
```

## Acceptance criteria

```text
- `pnpm --dir ApplicationShell/frontend lint:style-boundaries` exits 0 for valid fixtures.
- The same command reports each invalid fixture as expected failure in its output snapshot/test.
- `style-enforcement.md` documents every implemented rule and allowlist.
- `required-checks.md` references `style-enforcement.md`.
- `ui-binding-enforcement.md` references the executable script path.
```

## Handoff outputs

```text
- style-boundary rule table;
- allowlist table;
- valid/invalid fixture list;
- command output showing rule coverage.
```
