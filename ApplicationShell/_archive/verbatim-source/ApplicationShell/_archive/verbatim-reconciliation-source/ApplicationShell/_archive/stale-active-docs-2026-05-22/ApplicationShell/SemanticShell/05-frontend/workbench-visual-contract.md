---
id: semantic-shell-workbench-visual-contract
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/05-frontend/style-system.md
  - ApplicationShell/SemanticShell/05-frontend/theme-system.md
  - ApplicationShell/SemanticShell/05-frontend/settings-modal.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md
  - ApplicationShell/SemanticShell/05-frontend/test-selectors.md
testingDeps:
  - ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md
---

# Workbench Visual Contract

SemanticShell uses a compact IDE-style workbench visual model. The target feel is closer to VS Code than to a dashboard or marketing application: fixed chrome, bounded split panes, dense rows, small icon toolbars, explicit keyboard paths, shell-owned theme tokens, and contextual inspectors.

## Purpose

Make frontend specs concrete enough that implementation workers do not invent layout sizing, theme settings, icons, typography, density, selectors, or visual acceptance rules.

## Owner

SemanticShell owns this contract. Product contributions consume it and may not redefine shell layout, theme ownership, primitive wrappers, or visual tokens.

## Layout Sizing

The app shell occupies `100vw x 100vh`.

Stable chrome remains fixed:

| Region | Compact | Regular | Rule |
|---|---:|---:|---|
| TopBar | 48px | 56px | fixed height |
| ActivityBar | 48px | 48px | fixed width |
| Panel collapsed | 40px | 40px | fixed height |
| Toolbar row | 28px | 32px | fixed height |
| IconButton | 28px square | 32px square | fixed size |

Resizable regions use bounded split-pane sizing:

| Region | Default | Minimum | Maximum | Resize behavior |
|---|---:|---:|---:|---|
| ExplorerPane | 20% | 240px | 340px | horizontal, persisted |
| EditorArea | remaining | 480px | none | flexes after side panes |
| SecondarySideBar | 25% | 300px | 420px | horizontal, persisted, closable |
| Panel expanded | 30vh | 220px | 360px | vertical, persisted |

Implementation equivalent:

```text
ActivityBar = 48px fixed
ContentWidth = 100vw - ActivityBar
ExplorerPane = clamp(240px, 20%, 340px)
SecondarySideBar = clamp(300px, 25%, 420px)
EditorArea = remaining flexible width, min 480px
PanelExpanded = clamp(220px, 30vh, 360px)
```

When width is constrained, close SecondarySideBar before shrinking EditorArea below `480px`. ExplorerPane may collapse only through an explicit shell control, not by silent truncation.

Pane resize state belongs to the shell store and persists as layout state. Runtime implementation must store user-resized pane dimensions separately from server data.

## Scroll Ownership

| Area | Scroll owner |
|---|---|
| ExplorerPane | tree body only; pane header remains fixed |
| EditorArea | active surface body; surface header and command bar remain fixed |
| SecondarySideBar | inspector body only; inspector title remains fixed |
| Panel | active panel tab body |
| OperationDialog | log/output area only; title, progress, and actions remain fixed |
| SettingsModal | modal body; title and footer remain fixed |

## Theme Settings

Theme state is shell-owned:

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

Default settings:

```text
colorMode: system
density: compact
accent: blue
uiFontSize: 13
editorFontSize: 13
reducedMotion: false
highContrastBorders: false
```

Persistence key:

```text
semantic-shell.appearance.v1
```

Invalid stored settings are ignored and replaced by defaults. ThemeProvider writes:

```text
data-theme
data-density
data-accent
data-reduced-motion
data-high-contrast-borders
```

Semantic shell tokens:

```text
--shell-bg
--shell-surface
--shell-surface-muted
--shell-border
--shell-border-strong
--shell-text
--shell-text-muted
--shell-accent
--shell-accent-fg
--shell-success
--shell-warning
--shell-danger
--shell-focus-ring
```

Tailwind color keys map to semantic CSS variables only:

```text
shell.bg
shell.surface
shell.surfaceMuted
shell.border
shell.borderStrong
shell.text
shell.textMuted
shell.accent
shell.accentFg
shell.success
shell.warning
shell.danger
shell.focusRing
```

Product status colors map to shell variants or graph style hints. Products do not define raw colors, product ThemeProviders, or product CSS variable systems.

## Settings Appearance Controls

SettingsModal contains an Appearance tab with these controls:

| Control | Primitive | Options/range | State key | Selector |
|---|---|---|---|---|
| Theme mode | SegmentedControl | System, Light, Dark | `colorMode` | `shell.settings.appearance.colorMode` |
| Density | SegmentedControl | Compact, Regular | `density` | `shell.settings.appearance.density` |
| Accent | SwatchGroup | Blue, Green, Amber, Red, Neutral | `accent` | `shell.settings.appearance.accent` |
| UI font size | Stepper | 12-15 | `uiFontSize` | `shell.settings.appearance.uiFontSize` |
| Editor font size | Stepper | 11-16 | `editorFontSize` | `shell.settings.appearance.editorFontSize` |
| Reduced motion | Switch | off/on | `reducedMotion` | `shell.settings.appearance.reducedMotion` |
| High contrast borders | Switch | off/on | `highContrastBorders` | `shell.settings.appearance.highContrastBorders` |

Settings changes apply immediately and persist through the shell appearance store. Product settings do not appear in this first shell pass.

## Icon Catalog

Use Lucide icon names in specs. Icon-only controls require tooltip and aria label.

ActivityBar:

| Activity | Icon |
|---|---|
| Connections | `Cable` |
| Metadata Catalog | `Database` |
| Virtual Databases | `Network` |
| Function Packs | `PackageCode` |
| Management | `ServerCog` |
| Settings | `Settings` |

Graph toolbar:

| Control | Icon |
|---|---|
| Select | `MousePointer2` |
| Pan | `Hand` |
| Fit view | `Maximize` |
| Zoom in | `ZoomIn` |
| Zoom out | `ZoomOut` |
| Arrange | `LayoutGrid` |
| Add relationship | `GitBranchPlus` |
| New namespace | `FolderPlus` |

Common commands:

| Command | Icon |
|---|---|
| Save | `Save` |
| Delete | `Trash2` |
| Refresh metadata | `RefreshCw` |
| Import metadata | `Download` |
| Connect | `Plug` |
| Disconnect | `Unplug` |
| Test connection | `Activity` |
| Compile | `Hammer` |
| Publish | `UploadCloud` |
| Preview 200 | `Play` |
| Copy JDBC URL | `Copy` |
| Close | `X` |
| More actions | `MoreHorizontal` |

## Typography

Font families:

```text
UI: system-ui
Editor: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace
```

Type roles:

| Role | Compact | Regular | Weight |
|---|---|---|---|
| Base UI | 13px / 18px | 14px / 20px | regular |
| Shell title | 13px / 18px | 14px / 20px | medium |
| Pane header | 12px / 16px | 12px / 16px | medium |
| Tree row primary | 13px / 18px | 13px / 18px | regular |
| Table cell | 12px / 18px | 13px / 20px | regular |
| Form label | 12px / 16px | 12px / 16px | regular |
| Form input | 13px / 18px | 13px / 18px | regular |
| Inspector heading | 13px / 18px | 13px / 18px | semibold |
| Status/meta | 12px / 16px | 12px / 16px | regular |
| Code editor | settings-driven, default 13px / 20px | settings-driven, default 13px / 20px | regular |

Viewport-width font scaling is forbidden. Letter spacing is `0` unless a named tokenized exception is added for an accessibility-reviewed uppercase label.

Truncation rules:

- Tree rows are single-line ellipsis.
- Breadcrumb uses middle truncation.
- Table cells use ellipsis by default and show full value in a tooltip.
- Inspector values wrap only for descriptions, logs, SQL, and code.
- Buttons do not wrap; constrained commands become icon-only with tooltip and aria label.

## Compact Controls

Control defaults:

| Control | Compact | Regular |
|---|---:|---:|
| IconButton | 28px square | 32px square |
| Toolbar gap | 2px | 4px |
| Tree indentation | 12px per level | 12px per level |
| Tree row | 24px | 28px |
| Panel tab | 28px | 32px |
| Form field | 32px | 36px |
| Table row | 28px | 32px |
| Border | 1px | 1px |
| Radius | 4px | 4px |

Required primitive set:

```text
Button
IconButton
Toolbar
Dialog
AlertDialog
Input
Select
Checkbox
Switch
Tabs
Progress
Table
Tree
SplitPane
Tooltip
Separator
ScrollArea
EmptyState
StatusBadge
SegmentedControl
Stepper
SwatchGroup
```

## Keyboard Rules

- ActivityBar supports arrow-key navigation and Enter/Space activation.
- Tree supports arrow navigation, Enter selection, and context menu key or Shift+F10.
- Tabs support arrow navigation.
- Toolbar uses roving tabindex where the chosen implementation supports it.
- Escape closes non-blocking overlays.
- OperationDialog blocks background interaction while a blocking operation runs.

## Selector Rules

Command buttons use stable shell element identity plus command identity:

```text
data-testid="shell.command.button"
data-command-id="<command-id>"
```

Dynamic records use separate stable attributes:

```text
data-node-id="<uuid>"
data-surface-id="<surface-id>"
data-panel-id="<panel-id>"
data-row-id="<uuid-or-stable-row-id>"
data-column-id="<column-id>"
```

Do not select by text, class name, icon glyph, or layout.

## Visual Non-Goals

- No large dashboard cards for shell sections.
- No cards inside cards.
- No card-based page sections.
- No marketing empty states.
- No decorative gradients, blobs, or hero layouts.
- No multi-line ExplorerPane rows.
- No status badges in ExplorerPane rows unless the row itself is a status object, which current LeumitDB activities forbid.
- No product-local visual systems.

## Visual Acceptance Checks

Screenshots at 1440px and 1920px must satisfy:

- no overlapping controls;
- no clipped primary command labels unless an icon-only fallback with tooltip is specified;
- no dead empty panels;
- no debug labels;
- table columns remain readable or truncate with tooltip;
- SecondarySideBar can close;
- Panel can collapse and expand without hiding primary action controls;
- compact and regular density both keep stable row and toolbar dimensions;
- light, dark, accent, and high-contrast-border states retain readable text and visible focus rings.

## Failure Behavior

If a spec cannot satisfy this contract for a slice, mark the slice `blocked` with owner, impact, and unblock condition. Do not call it implementation-ready.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist]].
- Style-boundary checks remain in [[ApplicationShell/SemanticShell/08-quality/style-enforcement]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-261`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-261-001: Workbench Visual Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-261-002: Missing items `IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-261-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-261-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md` plus row `IRT-261` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-261`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-261-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component

### Component identity

| Field | Value |
|---|---|
| Component name | Workbench Visual Contract |
| Component type | support spec |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]], [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]], [[ApplicationShell/SemanticShell/05-frontend/test-selectors|test-selectors]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |
| Support reason | This note defines layout, density, typography, icons, selectors, and visual acceptance rules for consuming components; it is not mounted as UI. |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]] |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: support spec with no user route. |
| ActivityBar | N/A: no activity entry is created by this note. |
| ExplorerPane | N/A: no tree node is created by this note. |
| EditorArea | N/A: rendered EditorArea behavior belongs to consuming component specs. |
| SecondarySideBar | N/A: secondary content belongs to consuming component specs. |
| Panel | N/A: output/log/result placement belongs to consuming component specs. |
| OverlayHost/toast | N/A: overlays are owned by consuming component specs. |
| Session prerequisite | Inherited from the host product before SemanticShell mounts. |
| Permissions | No direct permission gate; consuming components apply contribution visibility and forbidden states. |
| Unauthenticated behavior | Inherited from host product; this support note is not mounted. |
| Unauthorized behavior | N/A for this support note; consumers render hidden, disabled, or forbidden states. |

### Wireframe

N/A: This note defines layout, density, typography, icons, selectors, and visual acceptance rules for consuming components; it is not mounted as UI. Wireframes are provided by consuming rendered specs: [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]].

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| N/A | This note has no rendered slot. | N/A | N/A: consuming components own visual states. |
| Support effect | Constrains consuming UI implementation. | Labels/icons declared by consumers. | Consumers must specify empty, loading, error, forbidden, selected, hover, and focus states when visible. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | No direct control is rendered by this support note. | N/A | N/A: support spec only. | N/A | N/A | N/A: controls are declared by consuming rendered specs. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | N/A | N/A | N/A | N/A | N/A: this support note does not render a table, tree, or list. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A: dialogs, menus, and popovers are owned by consuming rendered specs. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Support rules | SemanticShell spec ownership | This note content | Documentation change with review | Repository markdown state | Resource standard validation. |
| Rendered UI state | Consuming component specs | N/A here | N/A here | N/A here | Verified by consuming component tests. |
| Generated DTO state | Contract/codegen owners when listed | Generated-files manifest | Codegen command from linked contract | Generated output or explicit handwritten fallback | Codegen/check validators when generated output is consumed. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Consume support rule | N/A support dependency | Consuming component implementation | N/A local/spec-only | N/A | N/A | Consumer follows this support rule. | Consumer spec or validator flags missing ownership, selector, styling, or dependency boundary. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | no | N/A: no direct user input is rendered. |
| Backend validation | no | N/A: no backend request is made by this support note. |
| Product-rule validation | no | N/A: this note does not define product behavior. |
| Permission/security | yes | Consumers must not use this note to bypass SemanticShell ownership boundaries. |
| CSRF/session | no | N/A: support note performs no browser request. |
| SHACL/Jena | no | N/A: no semantic validation shape or report is rendered here. |
| No-secret logging | yes | This note authorizes no logging of secrets; consumers must redact sensitive values. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | N/A here; consuming components declare roles and labels. |
| Keyboard navigation | N/A here; consuming components declare tab order and shortcuts. |
| Focus order/restore | N/A here; consuming overlays/components own focus behavior. |
| Screen reader text | N/A here; consumers declare announcements and disabled reasons. |
| Contrast/tokens | Consumers use SemanticShell design variables and contrast rules. |
| Reduced motion | Consumers respect shell reduced-motion setting where visual motion exists. |
| Disabled explanation | Consumers provide visible or accessible disabled reasons. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | Inherited by consumers from workbench and primitive specs. |
| Typography | Inherited by consumers from workbench and primitive specs. |
| Color | This is the source for layout sizing, appearance settings, icon names, typography roles, compact-control dimensions, keyboard rules, and visual acceptance checks. |
| Border/radius/elevation | Inherited by consumers from shell primitive wrappers. |
| Icon size | Declared by consuming rendered specs. |
| Density | Compact/regular behavior declared by consuming rendered specs. |
| States | Consumers specify hover, focus, selected, error, loading, empty, and forbidden states. |
| Responsive behavior | Consumers specify pane bounds, scroll ownership, and narrow behavior. |
| Primitive source | Consumers use SemanticShell primitive wrappers only. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | If generated dependency changes, update the manifest and consuming implementation packet together. |
| Consuming rendered specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]] | If this support rule changes, consumers must update controls, state, styling, or acceptance criteria that rely on it. |
| Direct support dependencies | [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]], [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]], [[ApplicationShell/SemanticShell/05-frontend/test-selectors|test-selectors]] | Dependency changes require reviewing this note's support rules and generated-file boundary. |

### Acceptance criteria

- [ ] This note is explicitly classified as `support spec / not a rendered component`.
- [ ] Every visual subsection has an explicit N/A reason or points to consuming rendered specs.
- [ ] Consuming rendered specs are linked from `Component identity` and dependency sections.
- [ ] The controls, table/tree/list, and overlay manifests use the standard table headers.
- [ ] Generated-file usage is limited to this note's generated-files manifest and listed dependencies.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/Workbench Visual Contract`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/Workbench Visual Contract`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm any remaining failures are outside this assigned file set.
