---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 01 — Frontend Package and Style Root Scaffold

## Mission

Create the executable `ApplicationShell/frontend` package and the minimal style/theme root files needed by all following lanes.

## Dependencies

```text
Requires: LANE 00
Unblocks: LANE 02, LANE 03, LANE 04, LANE 05, LANE 06
```

## Allowed files

```text
ApplicationShell/frontend/package.json
ApplicationShell/frontend/pnpm-lock.yaml
ApplicationShell/frontend/index.html
ApplicationShell/frontend/vite.config.ts
ApplicationShell/frontend/tsconfig.json
ApplicationShell/frontend/tsconfig.node.json
ApplicationShell/frontend/eslint.config.js
ApplicationShell/frontend/vitest.config.ts
ApplicationShell/frontend/src/main.tsx
ApplicationShell/frontend/src/App.tsx
ApplicationShell/frontend/src/styles/globals.css
ApplicationShell/frontend/src/test/setup.ts
ApplicationShell/frontend/src/semantic-shell/index.ts
ApplicationShell/frontend/src/semantic-shell/app/AppShell.tsx
ApplicationShell/frontend/src/semantic-shell/theme/theme.css
ApplicationShell/frontend/src/semantic-shell/theme/themeTokens.ts
ApplicationShell/frontend/src/semantic-shell/theme/themeTypes.ts
ApplicationShell/frontend/src/semantic-shell/ui/utils.ts
ApplicationShell/frontend/src/semantic-shell/state/shellStore.ts
ApplicationShell/frontend/src/semantic-shell/events/ShellEventBus.ts
ApplicationShell/frontend/src/leumitdb/index.ts
ApplicationShell/frontend/src/generated/contracts/.gitkeep
ApplicationShell/SemanticShell/05-frontend/style-system.md
ApplicationShell/SemanticShell/05-frontend/resources/tailwind/tailwind-config-pattern.md
ApplicationShell/SemanticShell/05-frontend/resources/theme/token-table.md
```

## Forbidden files

```text
ApplicationShell/backend/**
ApplicationShell/LeumitDB/06-backend/**
docs/specs/**
ApplicationShell/_archive/**
```

## Implementation steps

### Step 1 — create package scripts

Create `ApplicationShell/frontend/package.json` with these scripts:

```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc --noEmit && vite build",
    "typecheck": "tsc --noEmit",
    "lint": "eslint .",
    "lint:style-boundaries": "node scripts/validate-style-boundaries.mjs",
    "test": "vitest run",
    "test:watch": "vitest"
  }
}
```

Add dependencies required by the first scaffold:

```text
@vitejs/plugin-react
vite
typescript
react
react-dom
vitest
@testing-library/react
@testing-library/jest-dom
jsdom
eslint
@eslint/js
typescript-eslint
lucide-react
clsx
tailwind-merge
class-variance-authority
```

Do not add product UI libraries beyond the primitive wrapper substrates in this lane.

### Step 2 — create minimal React entry

Create:

```text
src/main.tsx
src/App.tsx
src/semantic-shell/app/AppShell.tsx
```

`AppShell.tsx` renders the fixed shell frame skeleton:

```text
TopBar
ActivityBar
ExplorerPane
EditorArea
SecondarySideBar
Panel
OverlayHost
StatusToastHost
```

For lane 01, placeholders are allowed only as named shell region placeholders. Do not create product-specific content.

### Step 3 — create CSS roots

Create `src/styles/globals.css` with only:

```css
@import "../semantic-shell/theme/theme.css";

html,
body,
#root {
  height: 100%;
  margin: 0;
}

body {
  background: var(--background);
  color: var(--foreground);
  font-family: var(--shell-font-family);
  font-size: var(--shell-font-size);
  line-height: var(--shell-line-height);
}
```

Create `src/semantic-shell/theme/theme.css` with placeholder token values for light and dark mode. Lane 02 owns final token values.

### Step 4 — create initial docs

Create `ApplicationShell/SemanticShell/05-frontend/style-system.md` with:

```text
Purpose
Owner
State
Contracts
UI behavior
Failure behavior
Checks
Allowed CSS locations
Forbidden CSS locations
Theme token file map
Tailwind/shadcn wiring summary
```

Create curated resource notes:

```text
ApplicationShell/SemanticShell/05-frontend/resources/tailwind/tailwind-config-pattern.md
ApplicationShell/SemanticShell/05-frontend/resources/theme/token-table.md
```

Use resource frontmatter matching `ApplicationShell/spec-system.md`.

## Tests

Create these tests:

```text
ApplicationShell/frontend/src/semantic-shell/app/AppShell.test.tsx
ApplicationShell/frontend/src/test/setup.ts
```

Assertions:

```text
- AppShell renders all shell region labels.
- AppShell imports global CSS only through src/styles/globals.css.
- AppShell contains no product-specific labels beyond test placeholder text.
```

## Commands

```bash
pnpm --dir ApplicationShell/frontend install
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
```

## Acceptance criteria

```text
- `pnpm --dir ApplicationShell/frontend typecheck` exits 0.
- `pnpm --dir ApplicationShell/frontend lint` exits 0.
- `pnpm --dir ApplicationShell/frontend test` exits 0.
- `ApplicationShell/frontend/src/styles/globals.css` is the only global CSS entry.
- `ApplicationShell/frontend/src/semantic-shell/theme/theme.css` is the only theme CSS file created in this lane.
- No LeumitDB product theme provider exists.
```

## Handoff outputs

```text
- frontend package scaffold commit;
- list of created package scripts;
- AppShell screenshot or test output;
- known gaps handed to lane 02 and lane 04.
```
