---
id: settings-surface
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/settings-contribution-model.md
  - ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md
  - ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - OverlayHost stack implemented
  - Shell Tabs primitive implemented
  - SettingsRegistry implemented
---

# Settings Surface

Historical filename note: this file keeps the `settings-modal.md` path for existing links, but the required UI is now a **Settings Surface** rendered inside OverlayHost, not the old modal-only vertical form.

## Purpose

Settings provide a shell-owned, tabbed preference/configuration surface for SemanticShell and client products. The surface uses a shadcn/Radix-style Tabs primitive through SemanticShell wrappers and a declarative settings contribution model.

## Source decisions — 2026-05-21

- The old single-column Settings modal is rejected as the normative UI.
- Settings must be a tabbed surface with shell Appearance as the first tab.
- Client products may contribute settings tabs through `SettingsRegistry`.
- Product/client code contributes settings models and persistence adapters; SemanticShell renders controls.
- Settings remains an OverlayHost surface; it is not an activity and not an ExplorerPane node.
- User/admin CRUD is not allowed as a Settings tab. Base user administration belongs to first-class SemanticShell User Management unless a successor spec explicitly creates a settings exception.
- Closed dialogs and closed tabs must not leave pointer-blocking DOM overlays behind.

## Shell placement

```text
ActivityBar settings icon or shell command
  -> OverlayHost stack opens overlay.settings
  -> SettingsSurface
  -> Shell Tabs primitive backed by shadcn/Radix Tabs
  -> SettingsTabContribution content rendered by SemanticShell setting-row controls
```

| Placement concern | Required behavior |
|---|---|
| Route | No route required in v1. A future route may deep-link selected tab only if it still opens the same OverlayHost surface. |
| ActivityBar | Bottom settings icon opens `overlay.settings`. |
| ExplorerPane | N/A. Settings never appears as tree node. |
| EditorArea | N/A. Settings is overlay/surface, not editor content. |
| SecondarySideBar | N/A. Settings has internal help/description panels only. |
| Panel | N/A by default. Settings save errors remain inline. Long server-backed saves may additionally write a shell notification/Panel message when the contributing product declares it. |
| OverlayHost | Owns open/close, modality, focus trap, focus return, and background inertness. |
| Session prerequisite | Shell Appearance tab works without product session when local shell is available. Product tabs may declare authenticated/session requirements. |
| Unauthorized behavior | Hidden or disabled tab with non-leaking reason; forced activation renders forbidden tab content. |

## Visual target

Design intent: dense, professional workbench preferences surface; not a giant black form, not a card grid, not an activity page.

Desktop geometry:

- Width: `min(920px, calc(100vw - 64px))`.
- Height: `min(680px, calc(100vh - 64px))`.
- Header height: compact, with title, subtitle, and top-right Close.
- Tabs list: line-style horizontal list under header for desktop.
- Content: scrollable tab panel with section groups and setting rows.
- Footer: sticky action strip with reset/save/done actions according to dirty state.

Narrow geometry:

- Width: `calc(100vw - 24px)`.
- Height: `calc(100vh - 24px)`.
- Tabs may become horizontally scrollable or vertical only if shell responsive rules specify the breakpoint.
- Footer actions wrap; primary action remains last in tab order.

## Wireframes

### Desktop Settings surface

```text
OverlayHost scrim dims workbench; shell remains inert only while Settings is open.

┌────────────────────────────────────────────────────────────────────────────┐
│ Settings                                                        [Close]    │
│ Configure SemanticShell and product preferences for this workspace.        │
├────────────────────────────────────────────────────────────────────────────┤
│ [Appearance] [LeumitDB] [Integrations] [Advanced]                         │
├────────────────────────────────────────────────────────────────────────────┤
│ Appearance                                                                 │
│ Tune the workbench visual density and accessibility preferences.           │
│                                                                            │
│ ┌ Workbench theme ───────────────────────────────────────────────────────┐ │
│ │ Color mode       [ System | Light | Dark ]                             │ │
│ │ Density          [ Compact | Regular ]                                 │ │
│ │ Accent           [● Blue] [● Green] [● Amber] [● Red] [● Neutral]       │ │
│ └────────────────────────────────────────────────────────────────────────┘ │
│                                                                            │
│ ┌ Typography and accessibility ──────────────────────────────────────────┐ │
│ │ UI font size       [-] 13 [+]                                          │ │
│ │ Editor font size   [-] 13 [+]                                          │ │
│ │ Reduced motion     (off/on switch)                                     │ │
│ │ High contrast      (off/on switch)                                     │ │
│ └────────────────────────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────────────────────────┤
│ Last saved locally.                         [Reset tab] [Done]            │
└────────────────────────────────────────────────────────────────────────────┘
```

### Product contributed tab example

```text
┌────────────────────────────────────────────────────────────────────────────┐
│ Settings                                                        [Close]    │
├────────────────────────────────────────────────────────────────────────────┤
│ [Appearance] [LeumitDB Runtime] [Integrations]                            │
├────────────────────────────────────────────────────────────────────────────┤
│ LeumitDB Runtime                                                           │
│ Defaults that affect future LeumitDB operations.                           │
│                                                                            │
│ ┌ Runtime defaults ──────────────────────────────────────────────────────┐ │
│ │ Default runtime profile       [ PROD ▾ ]                               │ │
│ │ Preview row cap               [-] 200 [+]                              │ │
│ │ Show JDBC URL hints           (on/off switch)                          │ │
│ └────────────────────────────────────────────────────────────────────────┘ │
│                                                                            │
│ Validation summary appears here only when invalid.                         │
├────────────────────────────────────────────────────────────────────────────┤
│ Unsaved changes.                         [Revert] [Save changes] [Done]   │
└────────────────────────────────────────────────────────────────────────────┘
```

The product example demonstrates contribution mechanics; each concrete client tab still needs its own product spec, schema, backend/persistence map, and acceptance criteria before implementation.

## Tabs model

Settings tabs use the contribution model in [[ApplicationShell/SemanticShell/03-architecture/settings-contribution-model]].

Required built-in tab:

```ts
{
  id: 'shell.settings.appearance',
  label: 'Appearance',
  owner: 'shell',
  order: 0,
  applyMode: 'immediate',
  persistence: { scope: 'local', key: 'semantic-shell.appearance.v1' }
}
```

Tab selection behavior:

- Opening Settings selects the most recently used visible tab, falling back to Appearance.
- If the remembered tab is now hidden or disabled, select Appearance.
- If a requested tab id is invalid, show Appearance and record a non-blocking diagnostics event.
- Switching away from a draft tab with unsaved changes opens a shell confirmation prompt unless the tab declares safe auto-apply.

## Appearance controls

| Control ID | Label | Primitive | Options/range | Apply mode | State key | Selector |
|---|---|---|---|---|---|---|
| `shell.settings.appearance.colorMode` | Color mode | SegmentedControl | System, Light, Dark | immediate | `colorMode` | `shell.settings.appearance.colorMode` |
| `shell.settings.appearance.density` | Density | SegmentedControl | Compact, Regular | immediate | `density` | `shell.settings.appearance.density` |
| `shell.settings.appearance.accent` | Accent | SwatchGroup | Blue, Green, Amber, Red, Neutral | immediate | `accent` | `shell.settings.appearance.accent` |
| `shell.settings.appearance.uiFontSize` | UI font size | Stepper | 12-15 | immediate | `uiFontSize` | `shell.settings.appearance.uiFontSize` |
| `shell.settings.appearance.editorFontSize` | Editor font size | Stepper | 11-16 | immediate | `editorFontSize` | `shell.settings.appearance.editorFontSize` |
| `shell.settings.appearance.reducedMotion` | Reduced motion | Switch | off/on | immediate | `reducedMotion` | `shell.settings.appearance.reducedMotion` |
| `shell.settings.appearance.highContrastBorders` | High contrast borders | Switch | off/on | immediate | `highContrastBorders` | `shell.settings.appearance.highContrastBorders` |
| `shell.settings.appearance.reset` | Reset tab | Button | N/A | immediate confirmation optional | tab defaults | `shell.settings.appearance.reset` |
| `shell.settings.close` | Done / Close | Button | N/A | closes Settings | overlay state | `shell.settings.close` |

Implementation note: dropdown selects are not the default visual control for theme, density, accent, or booleans. Use segmented controls, swatches, steppers, and switches so the screen is compact and legible.

## Product tab controls

Every contributed tab must declare a controls manifest with these columns before it can be implementation-ready:

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command/API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| Required per product tab | Human label | Shell primitive type | Optional | Section/row | Exact behavior | Predicate | Explicit reason | Persistence/command | Exact key behavior | Stable selector |

Product tabs without this manifest are not implementation-ready.

## Dialogs, menus, and popovers

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `overlay.settings` | ActivityBar settings icon or `shell.settings.open` | Settings | Tabs, section controls, footer actions | Active tab trigger or first invalid/first control | Close restores opener focus; unsaved draft requires confirm | `shell.settings.open`, `shell.settings.close` |
| `settings.unsavedConfirm` | Tab switch/close with dirty draft tab | Unsaved settings changes | Discard, Continue editing, Save if valid | Continue editing | Escape continues editing; discard is explicit | `shell.settings.discardDraft`, optional `shell.settings.saveTab` |
| `settings.resetConfirm` | Reset tab when tab declares confirmation | Reset settings? | Cancel, Reset | Cancel | Escape cancels | `shell.settings.resetTab` |

Closed dialogs must render no overlay DOM that intercepts pointer events. This is a hard behavioral requirement.

## State ownership

| State | Owner |
|---|---|
| Open Settings overlay | OverlayHost stack. |
| Active settings tab | SettingsSurface shell state. |
| Built-in Appearance values | ThemeProvider/theme contract persistence. |
| Product tab values | Product settings contribution persistence adapter. |
| Dirty draft state | SettingsSurface tab controller. |
| Validation errors | SettingsSurface for client validation; product adapter for server validation. |
| Focus trap/return | OverlayHost. |

## Error and loading states

| State | UI behavior |
|---|---|
| Initial loading | Header and tabs render; active tab content shows compact skeleton rows. |
| Tab unavailable | Disabled tab with tooltip/description if visible; otherwise hidden. |
| Tab load failure | Tab content displays inline alert with Retry if adapter supports reload. |
| Save failure | Footer remains in dirty state; inline error appears at tab top and field rows where available. |
| Validation failure | Save disabled; first invalid control receives focus on submit attempt. |
| No product tabs | Only Appearance appears; no empty tab strip filler. |

## Accessibility

- The Tabs primitive must expose tablist, tab, and tabpanel roles through the shell wrapper.
- Arrow keys move focus between triggers; Enter/Space activates; Home/End jump to first/last trigger.
- Close button label is `Close settings`.
- The dialog/surface title is `Settings`.
- The active tab panel has an accessible name equal to the tab label.
- Validation summaries use `role="alert"` only when an attempted save fails or validation blocks submit.
- Focus returns to the settings icon/menu item that opened the surface.
- Background shell regions are inert while Settings is open and fully responsive after it closes.

## Required selectors

| Element | Selector / label |
|---|---|
| settings root | `data-testid="shell.settings.surface"` |
| tabs root | `data-testid="shell.settings.tabs"` |
| tab trigger | `data-testid="shell.settings.tab" data-settings-tab-id="{tabId}"` |
| tab panel | `data-testid="shell.settings.tabPanel" data-settings-tab-id="{tabId}"` |
| close button | role button `Close settings` |
| footer | `data-testid="shell.settings.footer"` |
| dirty state | `data-testid="shell.settings.dirtyState"` |
| validation summary | `data-testid="shell.settings.validationSummary"` |
| Appearance controls | selectors listed in Appearance controls table |

## Acceptance criteria

- [ ] Settings opens from the ActivityBar settings icon through OverlayHost.
- [ ] Settings renders a tabbed surface using the shell Tabs primitive backed by shadcn/Radix behavior.
- [ ] Appearance tab is first and includes all seven required controls with the specified primitives.
- [ ] Client/product tabs can be registered declaratively and are ordered, hidden, disabled, validated, and persisted by the contribution model.
- [ ] No product/client settings tab renders raw native controls or bypasses shell primitives.
- [ ] User/admin CRUD does not appear in Settings unless a future explicit settings exception spec exists.
- [ ] Closed Settings-related dialogs do not leave pointer-blocking overlays mounted.
- [ ] Pointer and keyboard interaction with ActivityBar, ExplorerPane, EditorArea, and Panel resumes after Settings closes.
- [ ] Visual QA captures Settings with Appearance and at least one contributed tab before implementation closure.

## Verification steps

1. Component test: render shell-only Settings and verify Appearance tab/control manifest.
2. Component test: register two product tabs and verify order, selectors, visibility, disabled reason, and active panel.
3. Component test: invalid draft tab blocks Save and focuses first invalid control.
4. Integration/browser test: open and close Settings; then click ActivityBar, ExplorerPane, EditorArea, and Panel controls to prove no invisible overlay remains.
5. Keyboard test: open Settings, navigate tabs by arrows/Home/End, toggle controls, close with button/Escape according to dirty-state policy, and verify focus returns.
6. Policy test: product settings code with raw native controls or unapproved user CRUD tab fails.

## References

- [[ApplicationShell/SemanticShell/03-architecture/settings-contribution-model]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs]]
- External source used for shadcn Tabs behavior: [shadcn/ui Tabs](https://ui.shadcn.com/docs/components/tabs)


## Historical reconciliation note

The 2026-05-20 implementation-ready reconciliation sections below are retained as evidence for the previous shell-only Settings Modal scope. For any future implementation packet after 2026-05-21, the authoritative behavior is the Settings Surface and Settings Contribution Model above. Any packet that still implements only the old single-tab/single-column modal is non-compliant with this amended spec.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-251`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.settings.modal.open` | ActivityBar/Explorer/menu selection | `SettingsModalContribution.open` | `local shell selection` | `none` | `SettingsModalViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.settings.modal.refresh` | Refresh button or initial load | `SettingsModalApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `SettingsModalView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.settings.modal.validate` | Field blur, form submit, or explicit validate command | `SettingsModalApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `SettingsModalCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.settings.modal.apply` | Primary action / Apply / Save / Compile | `SettingsModalApi.apply` | `POST SemanticShell command runtime service` | `SettingsModalCommandInput` | `SettingsModalCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.settings.modal.cancel` | Cancel button or Escape | `SettingsModalDialog.cancel` | `local UI-only` | `none` | `SettingsModalViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/settings-modal.md` plus row `IRT-251` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-251`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/workbench-contribution-contract` | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements]] | requirements input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/surface-theme-context.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/theme-state.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.invalid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.valid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/contract-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/executable-checks]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/traceability-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/requirements]] | requirements input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/schemas/contribution-manifest.schema.json]] | schema input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/contribution-manifest.invalid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/contribution-manifest.valid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/custom-renderer.invalid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/custom-renderer.valid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/contract-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/traceability-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-251-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-251-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-251-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-251-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

| Field | Value |
|---|---|
| Component name | Settings Modal |
| Component type | dialog |
| Atomic Design level | organism |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], [[ApplicationShell/SemanticShell/05-frontend/theme-system]], [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract]], [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local modal, no standalone product route. |
| ActivityBar | Settings icon opens OverlayHost SettingsModal. |
| ExplorerPane | N/A: no tree node. |
| EditorArea | N/A: modal overlays the shell frame. |
| SecondarySideBar | N/A: no secondary selection output. |
| Panel | N/A: no Panel output. |
| OverlayHost/toast | OverlayHost hosts SettingsModal; no toast required. |
| Session prerequisite | Inherited from host product. |
| Permissions | Visible to users allowed to open shell settings; product settings are absent in current scope. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Hide or disable settings entry if host forbids shell settings. |

### Wireframe

```text
OverlayHost
┌ SettingsModal: title [Close]
├ tabs: Appearance
├ Theme mode | Density | Accent
├ UI font size | Editor font size
├ Reduced motion | High contrast borders
└ footer [Close]
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Header | Settings title and close | Settings, X | open, closing |
| Tab list | Appearance tab | Appearance | selected |
| Appearance form | theme controls | field labels | valid, focused, changed |
| Footer | Close action | Close | enabled |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.settings.open | Open settings | icon button | Settings | ActivityBar bottom | Opens modal. | shell mounted and allowed. | settings hidden or forbidden. | local overlay open event | Enter/Space | `aria-label="Open settings"`, settings selector. |
| shell.settings.close | Close | button/icon button | X | header/footer | Closes modal. | modal open. | N/A. | local overlay close event | Escape or Enter/Space | `data-testid="shell.settings.close"`, `aria-label="Close settings"`. |
| shell.settingsModal.themeTab | Appearance | tab | none | tab list | Selects Appearance tab. | modal open. | N/A. | local tab event | Arrow keys per Tabs primitive | `data-testid="shell.settingsModal.themeTab"`. |
| shell.settings.appearance.colorMode | Theme mode | segmented control | none | Appearance form | Updates color mode. | modal open. | invalid option. | theme setter local UI-only | Arrow keys and Space | selector from test-selectors with group label. |
| shell.settings.appearance.density | Density | segmented control | none | Appearance form | Updates density. | modal open. | invalid option. | theme setter local UI-only | Arrow keys and Space | selector from test-selectors. |
| shell.settings.appearance.accent | Accent | swatch group | none | Appearance form | Updates accent. | modal open. | invalid option. | theme setter local UI-only | Arrow keys and Space | selector from test-selectors, swatches have text labels. |
| shell.settings.appearance.uiFontSize | UI font size | stepper | none | Appearance form | Updates UI font size 12-15. | within range. | min/max reached or invalid. | theme setter local UI-only | Arrow keys or buttons | selector from test-selectors. |
| shell.settings.appearance.editorFontSize | Editor font size | stepper | none | Appearance form | Updates editor font size 11-16. | within range. | min/max reached or invalid. | theme setter local UI-only | Arrow keys or buttons | selector from test-selectors. |
| shell.settings.appearance.reducedMotion | Reduced motion | switch | none | Appearance form | Toggles reduced motion. | modal open. | N/A. | theme setter local UI-only | Space | selector from test-selectors. |
| shell.settings.appearance.highContrastBorders | High contrast borders | switch | none | Appearance form | Toggles high-contrast borders. | modal open. | N/A. | theme setter local UI-only | Space | selector from test-selectors. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| settings-tabs | Appearance tab | Appearance | none | local tab key | N/A | no sorting or filtering | compact/regular tab height | tab selection | N/A: one tab in current scope. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| settings-modal | ActivityBar settings icon | Settings | Appearance controls and Close | first Appearance control or close button | Escape/Close closes and restores focus | local overlay event and theme setters | N/A: no destructive action. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Modal open | shell overlay state | settings icon click | open/close event | session only | overlay test. |
| Active tab | local component state | Appearance | tab selection | reset to Appearance on mount | tabs test. |
| Appearance settings | ThemeProvider/theme store | defaults or localStorage | primitive control changes | persisted at `semantic-shell.appearance.v1`; invalid storage falls back | theme test. |
| Generated DTO state | theme contract codegen when consumed | generated manifest | codegen command | repository artifact or fallback | codegen check. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open settings | local overlay open | SettingsModal.open | local UI-only | none | overlay state | modal opens and focus enters. | shell error UI if overlay unavailable. |
| Change appearance | theme setter | ThemeSettings.update | local UI-only | setting key/value | appearance state | attributes update and persist. | invalid value ignored or clamped. |
| Close settings | local overlay close | SettingsModal.close | local UI-only | none | overlay state | modal closes and focus returns. | N/A local close should not call backend. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Settings values match enumerations and numeric ranges. |
| Backend validation | no | N/A: settings are local shell preferences. |
| Product-rule validation | no | N/A: product settings are not rendered in current scope. |
| Permission/security | yes | Host may hide/disable settings entry; no secrets are stored. |
| CSRF/session | no | N/A: no backend request. |
| SHACL/Jena | no | N/A: appearance settings are not semantic data. |
| No-secret logging | yes | Invalid settings handling logs no secret values. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Dialog semantics through shell wrapper; controls are labelled. |
| Keyboard navigation | Tab cycles within modal; Tabs and controls support keyboard operation. |
| Focus order/restore | Focus enters modal and returns to settings icon. |
| Screen reader text | Swatches and switches have text labels. |
| Contrast/tokens | high contrast border setting honored. |
| Reduced motion | reducedMotion setting applies immediately. |
| Disabled explanation | Range limits and forbidden entry expose reason. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | modal body and form spacing from shell primitives. |
| Typography | UI font setting applies. |
| Color | theme/accent variables. |
| Border/radius/elevation | dialog primitive styles and high contrast border setting. |
| Icon size | ActivityBar/settings icon size from primitive API. |
| Density | compact/regular control sizes. |
| States | open, focused, selected tab, changed, invalid stored fallback. |
| Responsive behavior | modal body scrolls; header/footer fixed. |
| Primitive source | Dialog, Tabs, SegmentedControl, Stepper, Switch, SwatchGroup, Button wrappers. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Update if theme contract generated targets change. |
| Theme contract | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | Appearance schema changes update controls and validation. |
| OverlayHost | [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] | Overlay behavior changes update reachability and focus. |

### Acceptance criteria

- [ ] Settings opens only through ActivityBar and OverlayHost.
- [ ] Appearance tab contains the listed controls only for current scope.
- [ ] Changing each value updates shell attributes immediately and persists valid settings.
- [ ] Invalid persisted settings fall back to defaults without crashing.
- [ ] No product settings tab is rendered without a successor concrete product setting spec.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/settings-modal.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/settings-modal.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run the component or visual checks listed in this section.

## Boundary correction — User Management is not Settings — 2026-05-21

User Management is first-class SemanticShell shell UI and backend machinery, opened from the TopBar admin user icon. It is not a Settings tab.

Settings product tabs may configure preferences. They must not manage shell users, administrators, passwords, or product access matrices. Product-specific access matrices belong under the User Management tab contribution model in [[ApplicationShell/SemanticShell/03-architecture/user-management-model]].
