---
id: frontend-ui-spec-completeness-vscode-workbench-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/SemanticShell/05-frontend/frontend-root.md
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/05-frontend/style-system.md
  - ApplicationShell/SemanticShell/05-frontend/theme-system.md
  - ApplicationShell/SemanticShell/05-frontend/settings-modal.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md
  - ApplicationShell/SemanticShell/05-frontend/test-selectors.md
  - ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md
  - ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md
testingDeps:
  - ApplicationShell/SemanticShell/08-quality/style-enforcement.md
  - ApplicationShell/LeumitDB/08-quality/required-checks.md
---

# Frontend UI Spec Completeness and VS Code Workbench Plan

> **For implementation workers:** execute task-by-task and update checkbox state in this file. This plan is spec-first. Do not claim implementation-ready until the edited specs include concrete controls, state ownership, selectors, acceptance checks, and no unresolved future-discovery language.

## Goal

Close the frontend spec gaps found in the no-op UX review by making ApplicationShell and LeumitDB UI specs concrete enough for a cold implementation worker to build a compact VS Code-style workbench without guessing layout sizing, theme behavior, icons, typography, compact controls, selectors, or visual acceptance criteria.

## Adopted Defaults

- [x] AD1. Use a bounded split-pane layout, not pure pixel layout and not pure percentage layout.
- [x] AD2. Keep stable chrome fixed: ActivityBar, TopBar, toolbar height, icon button size, row height, collapsed panel height.
- [x] AD3. Use `clamp()` or equivalent min/default/max rules for resizable panes.
- [x] AD4. Make SemanticShell the only owner of theme provider, CSS variables, Tailwind semantic color mapping, primitive wrappers, and settings UI.
- [x] AD5. Use Lucide icon names explicitly in specs unless a specific component already has a stronger local icon source.
- [x] AD6. Define typography through shell tokens and density variants, not one-off font sizes in product specs.
- [x] AD7. Optimize for a compact, keyboard-friendly, VS Code-style workbench: flat panes, thin borders, small toolbars, context menus, inspectors, tabs, split panes, and panel output.
- [x] AD8. Resolve selector convention in favor of shell structural selectors plus `data-command-id` for command identity.
- [x] AD9. Keep ExplorerPane rows single-line and object-identifying only; put status/detail metadata in editor surfaces or inspectors.
- [x] AD10. Avoid cards, marketing empty states, decorative gradients, oversized controls, multi-line explorer rows, and product-local visual systems.

## Scope

In scope:

- [x] S1. Update frontend design specs only in ApplicationShell/SemanticShell and ApplicationShell/LeumitDB.
- [x] S2. Add one canonical Workbench Visual Contract spec if it reduces duplication.
- [x] S3. Add or update checklists/gates so visual spec completeness is verifiable.
- [x] S4. Add explicit control tables, icon catalogs, typography tokens, theme settings, selector rules, and visual acceptance checks.

Out of scope for this plan file:

- [ ] O1. Runtime React implementation in `/Users/anahum/git/leumitdb`.
- [ ] O2. Package dependency installation.
- [ ] O3. Playwright implementation.
- [ ] O4. Product readiness claims.

## Target Files

Primary spec files:

- [ ] TF1. `ApplicationShell/SemanticShell/05-frontend/shell-frame.md`
- [ ] TF2. `ApplicationShell/SemanticShell/05-frontend/style-system.md`
- [ ] TF3. `ApplicationShell/SemanticShell/05-frontend/theme-system.md`
- [ ] TF4. `ApplicationShell/SemanticShell/05-frontend/settings-modal.md`
- [ ] TF5. `ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md`
- [ ] TF6. `ApplicationShell/SemanticShell/05-frontend/test-selectors.md`
- [ ] TF7. `ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md`
- [ ] TF8. `ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md`

Allowed new files:

- [ ] NF1. `ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md`
- [ ] NF2. `ApplicationShell/SemanticShell/05-frontend/resources/workbench-visual-contract/README.md`
- [ ] NF3. `ApplicationShell/SemanticShell/05-frontend/resources/workbench-visual-contract/control-completeness-template.md`

Forbidden changes:

- [ ] F1. Do not edit `.obsidian/**`.
- [ ] F2. Do not mutate implementation packet files unless this plan is explicitly expanded into packet production.
- [ ] F3. Do not edit `/Users/anahum/git/leumitdb` runtime code from this plan pass.
- [ ] F4. Do not introduce product-local theme providers, raw primitive exceptions, or hardcoded product colors.

## Lane A - Workbench Visual Contract

Owner: UX/spec worker.

- [x] A1. Create `workbench-visual-contract.md` as the canonical visual contract for ApplicationShell frontend specs.
- [x] A2. Define the layout model as `100vw x 100vh` shell with fixed chrome and bounded split panes.
- [x] A3. Specify default desktop layout:
  - ActivityBar: `48px` fixed.
  - TopBar: `48px compact`, `56px regular`.
  - ExplorerPane: `clamp(240px, 20%, 340px)`.
  - EditorArea: flexible remaining width, minimum `480px`.
  - SecondarySideBar: `clamp(300px, 25%, 420px)`.
  - Panel expanded: `clamp(220px, 30vh, 360px)`.
  - Panel collapsed: `40px`.
- [x] A4. Specify persistence rules for user-resized pane sizes.
- [x] A5. Specify narrow-width behavior: closable SecondarySideBar before shrinking EditorArea below minimum.
- [x] A6. Specify scroll-container ownership for ExplorerPane, EditorArea body, SecondarySideBar, Panel, and OperationDialog.
- [x] A7. Add explicit visual non-goals: no cards-as-sections, no gradients/orbs, no decorative hero layouts, no multi-line explorer rows.
- [x] A8. Link `workbench-visual-contract.md` from `shell-frame.md`, `style-system.md`, LeumitDB UI descriptions, and E2E screen model.

Acceptance:

- [x] AC-A1. A cold worker can compute default pane sizes at 1440px and 1920px without guessing.
- [x] AC-A2. Every shell region has fixed/flex/clamp behavior and scroll ownership.
- [x] AC-A3. Visual non-goals are explicit and enforceable in review.

## Lane B - Theme, Tailwind, and Settings Management

Owner: theme/spec worker.

- [x] B1. Update `theme-system.md` and `style-system.md` with a concrete shell token inventory.
- [x] B2. Define `ShellAppearanceSettings`:

```ts
type ShellAppearanceSettings = {
  colorMode: 'system' | 'light' | 'dark'
  density: 'compact' | 'regular'
  accent: 'blue' | 'green' | 'amber' | 'red' | 'neutral'
  uiFontSize: 12 | 13 | 14 | 15
  editorFontSize: 11 | 12 | 13 | 14 | 15 | 16
  reducedMotion: boolean
  highContrastBorders: boolean
}
```

- [x] B3. Update `settings-modal.md` with concrete Appearance controls:
  - Theme mode segmented control: System, Light, Dark.
  - Density segmented control: Compact, Regular.
  - Accent swatch group: Blue, Green, Amber, Red, Neutral.
  - UI font size stepper: 12-15.
  - Editor font size stepper: 11-16.
  - Reduced motion switch.
  - High contrast borders switch.
- [x] B4. Define persistence key `semantic-shell.appearance.v1`.
- [x] B5. Define invalid storage recovery: ignore invalid values and fall back to System, Compact, Blue, 13px UI, 13px editor, reduced motion false, high contrast false.
- [x] B6. Define DOM attributes written by ThemeProvider: `data-theme`, `data-density`, `data-accent`, `data-reduced-motion`, `data-high-contrast-borders`.
- [x] B7. Define Tailwind mapping rule: Tailwind classes may reference semantic CSS variables only for shell colors.
- [x] B8. Add a required semantic Tailwind color map:
  - `shell.bg`
  - `shell.surface`
  - `shell.surfaceMuted`
  - `shell.border`
  - `shell.borderStrong`
  - `shell.text`
  - `shell.textMuted`
  - `shell.accent`
  - `shell.accentFg`
  - `shell.success`
  - `shell.warning`
  - `shell.danger`
  - `shell.focusRing`
- [x] B9. Specify that product status colors map to shell variants and may not define raw colors.
- [x] B10. Update style-boundary rules/checklist expectations to reject product-local theme settings, hardcoded product colors, and raw Tailwind color drift where practical.

Acceptance:

- [x] AC-B1. Theme settings are specified down to control type, option labels, state type, storage key, DOM attributes, and fallback behavior.
- [x] AC-B2. Tailwind usage is concrete enough to implement without inventing token names.
- [x] AC-B3. Product contribution specs consume theme settings but do not own theme state.

## Lane C - Explicit Icon Catalog

Owner: UX/spec worker.

- [x] C1. Add an explicit icon catalog section to `workbench-visual-contract.md`.
- [x] C2. Use Lucide names for ActivityBar:
  - Connections: `Cable`
  - Metadata Catalog: `Database`
  - Virtual Databases: `Network`
  - Function Packs: `PackageCode`
  - Management: `ServerCog`
  - Settings: `Settings`
- [x] C3. Use Lucide names for graph toolbar:
  - Select: `MousePointer2`
  - Pan: `Hand`
  - Fit view: `Maximize`
  - Zoom in: `ZoomIn`
  - Zoom out: `ZoomOut`
  - Arrange: `LayoutGrid`
  - Add relationship: `GitBranchPlus`
  - New namespace: `FolderPlus`
- [x] C4. Use Lucide names for common commands:
  - Save: `Save`
  - Delete: `Trash2`
  - Refresh metadata: `RefreshCw`
  - Import metadata: `Download`
  - Connect: `Plug`
  - Disconnect: `Unplug`
  - Test connection: `Activity`
  - Compile: `Hammer`
  - Publish: `UploadCloud`
  - Preview 200: `Play`
  - Copy JDBC URL: `Copy`
  - Settings: `Settings`
  - Close: `X`
  - More actions: `MoreHorizontal`
- [ ] C5. Update LeumitDB command/control descriptions so every behavior-bearing command row has `Icon`, `Label`, `Tooltip`, `Command id`, and `Disabled reason`.
- [x] C6. Define icon-only rule: icon-only controls require tooltip and aria label; text+icon controls require both icon and label in the spec.

Acceptance:

- [x] AC-C1. No graph toolbar or ActivityBar entry is described by generic icon prose only.
- [x] AC-C2. Every icon-only control has tooltip and aria-label requirements.
- [x] AC-C3. Product specs can override only by documenting why the canonical icon is unsuitable.

## Lane D - Typography and Density Tokens

Owner: UX/spec worker.

- [x] D1. Add typography tokens to `workbench-visual-contract.md`.
- [x] D2. Define font families:
  - UI: `system-ui`.
  - Editor: `ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace`.
- [x] D3. Define compact and regular typography:
  - Base UI: `13px/18px compact`, `14px/20px regular`.
  - Pane header: `12px/16px`, medium.
  - Tree row primary: `13px/18px`.
  - Table cell: `12px/18px compact`, `13px/20px regular`.
  - Form label: `12px/16px`.
  - Form input: `13px/18px`.
  - Inspector heading: `13px/18px`, semibold.
  - Status/meta: `12px/16px`.
  - Code editor: settings-driven `editorFontSize`, default `13px/20px`.
- [x] D4. Define truncation rules:
  - Tree rows single-line ellipsis.
  - Breadcrumb middle-truncate.
  - Table cells ellipsis by default with tooltip on hover.
  - Inspector values wrap only for descriptions, logs, and long SQL/code fragments.
  - Buttons do not wrap; use icon-only with tooltip when space is constrained.
- [x] D5. Define that viewport-width font scaling is forbidden.
- [x] D6. Define that letter spacing is `0` unless a specific accessibility-reviewed uppercase label requires a tokenized exception.

Acceptance:

- [x] AC-D1. Typography is tokenized and density-aware.
- [x] AC-D2. Specs describe truncation behavior for shell, tree, table, inspector, and buttons.
- [x] AC-D3. No product spec needs to invent local font sizes.

## Lane E - Compact VS Code-Style Control Contract

Owner: UX/spec worker.

- [x] E1. Update `ui-primitive-api.md` with compact control sizing rules.
- [x] E2. Promote or explicitly include these primitives because current UI needs them:
  - `ScrollArea`
  - `EmptyState`
  - `StatusBadge`
  - `SegmentedControl`
  - `Stepper`
  - `SwatchGroup`
- [x] E3. Define compact control defaults:
  - IconButton: `28x28 compact`, `32x32 regular`.
  - Toolbar gap: `2px compact`, `4px regular`.
  - Tree indentation: `12px` per level.
  - Tree row: `24px compact`, `28px regular`.
  - Panel tab: `28px compact`, `32px regular`.
  - Form field: `32px compact`, `36px regular`.
  - Table row: `28px compact`, `32px regular`.
  - Border: `1px`.
  - Radius: `4px`.
- [x] E4. Define component density behavior for Button, IconButton, Toolbar, Input, Select, Tree, Table, Tabs, Dialog, OperationDialog, SplitPane, and Panel.
- [x] E5. Define keyboard expectations:
  - ActivityBar arrow navigation.
  - Tree arrow navigation and context menu key.
  - Tabs arrow navigation.
  - Toolbar roving tabindex where appropriate.
  - Escape closes non-blocking overlays.
  - OperationDialog blocks background interaction when operation is blocking.
- [x] E6. Update shell and LeumitDB specs to use no cards inside cards and no card-based page sections.

Acceptance:

- [x] AC-E1. Compact mode can be implemented without guessing row heights, button sizes, gaps, or radius.
- [x] AC-E2. Needed primitives are not deferred if a current concrete screen requires them.
- [x] AC-E3. Keyboard behavior is specified for shell navigation and common controls.

## Lane F - Selector Convention Reconciliation

Owner: quality/spec worker.

- [x] F1. Update `test-selectors.md` as the single source of truth.
- [x] F2. Resolve command selectors to:

```text
data-testid="shell.command.button"
data-command-id="<command-id>"
```

- [x] F3. Define product stable IDs for non-command elements only, or as record-specific attributes when needed.
- [x] F4. Update `e2e-screen-model.md` to remove command IDs encoded into `data-testid`.
- [x] F5. Add selector patterns for:
  - `data-node-id="<uuid>"`
  - `data-surface-id="<surface-id>"`
  - `data-panel-id="<panel-id>"`
  - `data-row-id="<uuid-or-stable-row-id>"`
  - `data-column-id="<column-id>"`
- [x] F6. Add examples for selecting command buttons, tree rows, graph nodes, table cells, panel tabs, and operation dialog controls.

Acceptance:

- [x] AC-F1. There is no conflict between SemanticShell selector rules and LeumitDB E2E screen model.
- [x] AC-F2. Tests can identify action identity without relying on labels, icons, class names, or command ids inside `data-testid`.

## Lane G - LeumitDB Control Completeness

Owner: LeumitDB UX/spec worker.

- [x] G1. Update `shell-contribution-ui-descriptions.md` to use the Workbench Visual Contract instead of local pixel-only layout prose.
- [x] G2. Convert LeumitDB shared shell frame to fixed chrome plus bounded split-pane defaults.
- [ ] G3. Add control completeness tables for:
  - Connections activity.
  - Metadata Catalog activity.
  - Virtual Databases activity.
  - Function Packs activity.
  - Management activity.
  - Login screen.
- [ ] G4. For every command/control row include:
  - Region.
  - Control.
  - Shell primitive.
  - Icon.
  - Label.
  - Tooltip.
  - Command/event id.
  - Disabled/read-only/loading/empty/error state.
  - State owner.
  - Selector.
  - Acceptance check.
- [x] G5. Add default disabled reasons for blocked controls:
  - missing active connection;
  - missing selection;
  - validation errors;
  - command already running;
  - insufficient permission;
  - unsupported surface binding.
- [x] G6. Add visual acceptance examples for 1440px and 1920px:
  - no overlapping controls;
  - no clipped primary command labels;
  - no dead empty panels;
  - no debug labels;
  - table columns remain readable or truncate with tooltip;
  - SecondarySideBar can close;
  - Panel can collapse and expand without hiding primary action controls.

Acceptance:

- [ ] AC-G1. Every behavior-bearing visible control in LeumitDB has a command/event/state/selector row.
- [x] AC-G2. Product specs inherit icons, typography, and density from the shell contract.
- [x] AC-G3. Visual acceptance is concrete enough for screenshot review.

## Lane H - Quality Gates and Review Checklist

Owner: quality/spec worker.

- [x] H1. Add a frontend UI-spec completeness checklist to the relevant quality spec or as a resource under `SemanticShell/08-quality/resources`.
- [x] H2. Checklist must fail a ready claim if any frontend packet lacks:
  - bounded layout rules;
  - concrete theme/settings behavior;
  - explicit icons;
  - typography tokens;
  - compact control sizes;
  - selector convention;
  - state ownership;
  - visual acceptance checks.
- [x] H3. Add grep/review guard suggestions for vague UI language:

```bash
rg -n "appropriate icon|appropriate control|TBD|TODO|later|render a graph|render a table|pixel-perfect|use a card|nice UI" ApplicationShell/SemanticShell/05-frontend ApplicationShell/LeumitDB/05-frontend
```

- [x] H4. Add status truth rule: dossier/spec completion does not imply runtime implementation or product readiness.
- [x] H5. Add review prompts for 1440px, 1920px, compact, regular, light, dark, and high-contrast border states.

Acceptance:

- [x] AC-H1. A reviewer has an explicit checklist for frontend spec completeness.
- [x] AC-H2. Vague UI instructions are either eliminated or explicitly marked as non-ready.
- [x] AC-H3. The quality gate distinguishes spec completeness from runtime implementation evidence.

## Lane I - Verification

Owner: main thread.

- [x] I1. Verify plan file exists and is tracked by git status.
- [x] I2. Run Markdown/frontmatter spot checks on changed files.
- [x] I3. Run grep for unresolved vague UI language in touched frontend specs.
- [ ] I4. Run resource/readiness validators if existing validator scope supports these files. Partial: `validate-resource-standard.py --root ApplicationShell/SemanticShell` passes. `validate-resource-standard.py --root ApplicationShell/LeumitDB` remains blocked by existing non-UI implementation-packet/backend issues outside this slice.
- [x] I5. Run `git diff --check -- ApplicationShell`.
- [x] I6. Update this plan with completed checkboxes and any blockers.
- [x] I7. Summarize changed files, skipped commands, blockers, and next implementation step.

## Implementation Summary - 2026-05-20

Changed by this pass:

- [x] Added `ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md`.
- [x] Added `ApplicationShell/SemanticShell/05-frontend/resources/workbench-visual-contract/README.md`.
- [x] Added `ApplicationShell/SemanticShell/05-frontend/resources/workbench-visual-contract/control-completeness-template.md`.
- [x] Added `ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md`.
- [x] Updated SemanticShell shell frame, style, theme, settings, primitive API, selector, resource index, style enforcement, and required-check specs.
- [x] Updated LeumitDB shell contribution UI descriptions and E2E screen model to consume the Workbench Visual Contract and shell command selector convention.
- [x] Removed vague `later` wording from frontend spec files scanned by the UI grep guard.

Verification:

- [x] `git diff --check -- SemanticShell/05-frontend SemanticShell/08-quality LeumitDB/05-frontend LeumitDB/08-quality plans/frontend-ui-spec-completeness-vscode-workbench-2026-05-20.md`
- [x] `rg -n "appropriate icon|appropriate control|TBD|TODO|later|render a graph|render a table|pixel-perfect|use a card|nice UI" ApplicationShell/SemanticShell/05-frontend ApplicationShell/LeumitDB/05-frontend`
- [x] `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell`
- [ ] `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB` blocked by existing non-UI issues outside this slice.

Remaining follow-up:

- [ ] Complete full LeumitDB per-activity control completeness tables for Function Packs, Virtual Databases, Management, and Login.
- [ ] Re-run LeumitDB resource-standard after existing implementation-packet/backend resource issues are resolved or scoped out.

## Suggested Implementation Order

- [ ] IO1. Lane A first: create canonical Workbench Visual Contract.
- [ ] IO2. Lane B next: make theme/settings/Tailwind concrete.
- [ ] IO3. Lane C, D, and E in parallel if multi-agent execution is used.
- [ ] IO4. Lane F after selector decisions are stable.
- [ ] IO5. Lane G after shell defaults are stable so LeumitDB consumes rather than duplicates them.
- [ ] IO6. Lane H last to encode what was made concrete.
- [ ] IO7. Lane I final verification.

## Multi-Agent Split If Used

- [ ] MA1. Agent 1 owns `workbench-visual-contract.md`, shell frame links, icon catalog, and typography.
- [ ] MA2. Agent 2 owns theme/settings/Tailwind specs.
- [ ] MA3. Agent 3 owns selector reconciliation and quality checklist.
- [ ] MA4. Agent 4 owns LeumitDB control completeness tables.
- [ ] MA5. Main thread integrates, checks consistency, updates this plan, and verifies no forbidden files were touched.

## Completion Definition

- [x] CD1. The new plan is persisted in `ApplicationShell/plans/`.
- [x] CD2. All adopted defaults are represented in concrete spec tasks.
- [x] CD3. Every lane has checkbox tasks and acceptance criteria.
- [x] CD4. The plan names target files, allowed new files, and forbidden files.
- [x] CD5. The plan is no-op with respect to runtime implementation until explicitly executed.
