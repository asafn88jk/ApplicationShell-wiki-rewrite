---
id: workbench-contribution-model
status: draft
kind: architecture
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Workbench Contribution Model

A workbench contribution adds product behavior to SemanticShell without taking over the shell UI.

It registers activities, explorer node classes, editor surface bindings, commands, validators, UI bindings, optional secondary content, optional panel tabs, optional settings sections, and optional narrow render adapters.

## Runtime rule

```text
SemanticShell owns UI structure and surface runtime.
Contributions own domain behavior and surface bindings.
```

The shell may import generic surface packages. Product code is loaded through registered contribution modules.

## Contribution shape

```ts
type WorkbenchContribution = {
  id: string
  label: string

  registerActivities(registry: ActivityRegistry): void
  registerNodeClasses(registry: NodeClassRegistry): void
  registerSurfaceBindings(registry: EditorSurfaceRegistry): void
  registerCommands(registry: CommandRegistry): void
  registerValidators(registry: ValidationRegistry): void
  registerUiBindings?(registry: UiBindingRegistry): void
  registerAdapters?(registry: RenderAdapterRegistry): void
  registerPanelTabs?(registry: PanelTabRegistry): void
  registerSecondaryContent?(registry: SecondaryContentRegistry): void
  registerSettings?(registry: SettingsRegistry): void
}
```

## Activity registration

```ts
type ActivityContribution = {
  id: string
  label: string
  icon: string
  explorerRootNodeKind: string
  defaultNodeId?: string
  commandIds?: string[]
  layout?: ActivityLayoutContribution
}

type ActivityLayoutContribution = {
  activityId: string
  explorerInitialWidth?: number
  secondaryInitialWidth?: number
  panelInitialHeight?: number
  panelInitiallyOpen?: boolean
}
```

Rules:

- Activity explorer contains manageable or displayable domain items. Some node kinds may be read-only.
- Settings do not appear in the explorer tree.
- One pane has one responsibility.
- Activity layout controls initial sizes only; it does not define new shell regions.

## Node class registration

```ts
type NodeClassContribution = {
  kind: string
  label: string
  icon?: string
  parentKinds?: string[]
  childKinds?: string[]
  crud?: {
    canCreate?: boolean
    canRename?: boolean
    canDelete?: boolean
  }
  editorSurfaceSet: EditorSurfaceSetRef
  commandIds: string[]
}

type EditorSurfaceSetRef = {
  defaultBindingId: string
  variants: EditorSurfaceVariantRef[]
}

type EditorSurfaceVariantRef = {
  id: string
  label: string
  surfaceKind: EditorSurfaceKind
  bindingId: string
}
```

Every editable node class has exactly one editor surface set. The set may contain one or more declared variants. Only one variant is active in `EditorArea` at a time.

## Surface binding registration

A surface binding tells the shell how to load and run a surface for a node class.

```ts
type EditorSurfaceContribution = {
  id: string
  surfaceKind: EditorSurfaceKind
  nodeKinds: string[]
  loadModel(input: SurfaceLoadInput): Promise<SurfaceModel>
  getCommands?(ctx: SurfaceContext): CommandPlacement[]
  validateChange?(change: SurfaceChange): Promise<ValidationResult>
  applyChange?(change: SurfaceChange): Promise<SurfaceApplyResult>
  mapValidationTarget?(target: ValidationTarget): SurfaceTarget | null
}
```

## Command registration

Commands are shared across explorer menus, editor toolbar buttons, surface context menus, command palette, Panel actions, and OperationDialog actions.

```ts
type CommandContribution = {
  id: string
  label: string
  icon?: string
  scope: 'activity' | 'primary-selection' | 'secondary-selection' | 'surface'
  placements: CommandPlacement[]
  preview?: boolean
  payloadSchema?: JsonSchema
}
```

All backend-changing commands go through the command runtime.

## Secondary content registration

SecondarySideBar content depends on explicit contribution and active editor context.

```ts
type SecondaryContentContribution = {
  id: string
  label: string
  kind: 'inspector' | 'validation' | 'details' | 'custom'
  bindingId: string
  surfaceVariantId?: string
  targetKinds: string[]
  commandIds?: string[]
}
```

Inspector is only one secondary content kind. Secondary content is specific to the active surface binding/variant.

## Panel tab registration

Panel tabs are explicit per activity.

```ts
type PanelTabContribution = {
  id: string
  activityId: string
  label: string
  icon?: string
  role: 'problems' | 'output' | 'progress' | 'results' | 'logs' | 'custom'
  initialVisible?: boolean
}
```

If the active activity contributes no tabs, Panel is hidden.

## Settings registration

The shell owns one tabbed SettingsModal. Contributions may add tabs or sections.

```ts
type SettingsTabContribution = {
  id: string
  label: string
  icon?: string
  order?: number
  sections: SettingsSectionContribution[]
}

type SettingsSectionContribution = {
  id: string
  label: string
  bindingId: string
}
```

The first settings tab is the shell Appearance tab (`shell.settings.appearance`).

## Render adapter registration

Render adapters are optional and narrow.

```ts
type RenderAdapterContribution =
  | GraphNodeRenderAdapter
  | GraphEdgeRenderAdapter
  | TableCellRenderAdapter
  | FormFieldRenderAdapter
  | CodeLanguageAdapter
```

A render adapter receives shell-provided props and callbacks. It does not reach into shell stores directly.

## Duplicate ids

Duplicate activity ids, node kind ids, binding ids, command ids, adapter ids, panel tab ids, secondary content ids, and settings ids fail startup.

## State and events

Contributions use SemanticShell state buckets from [[ApplicationShell/SemanticShell/03-architecture/state-management|state-management]].

Contributions may emit product-prefixed events through [[ApplicationShell/SemanticShell/03-architecture/event-bus|event-bus]], but saved data changes still go through command runtime or typed backend APIs.

## UI bindings and theme

Contributions may register UI bindings for declared surface slots, settings sections, and command placements.

They consume the shell theme from [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]] and use primitives from [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]].

Contributions do not define separate theme providers.

## Purpose

Define the runtime shape and boundaries for Workbench Contribution Model.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-207`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.workbench.contribution.model.open` | Workbench Contribution Model | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.workbench.contribution.model.open` | `data-testid="shell.workbench.contribution.model.open"; aria-label="Open Workbench Contribution Model"` |
| `shell.workbench.contribution.model.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.workbench.contribution.model.refresh` | `data-testid="shell.workbench.contribution.model.refresh"` |
| `shell.workbench.contribution.model.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.workbench.contribution.model.filter.local` | `data-testid="shell.workbench.contribution.model.search"` |
| `shell.workbench.contribution.model.list` | Workbench Contribution Model list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.workbench.contribution.model.select` | `data-testid="shell.workbench.contribution.model.list"; role="tree" or role="table"` |
| `shell.workbench.contribution.model.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.workbench.contribution.model.apply` | `data-testid="shell.workbench.contribution.model.primary"` |
| `shell.workbench.contribution.model.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.workbench.contribution.model.select` | `data-testid="shell.workbench.contribution.model.details"` |
| `shell.workbench.contribution.model.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.workbench.contribution.model.cancel` | `data-testid="shell.workbench.contribution.model.cancel"` |
| `shell.workbench.contribution.model.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.workbench.contribution.model.submit` | `data-testid="shell.workbench.contribution.model.submit"` |
| `shell.workbench.contribution.model.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.workbench.contribution.model.error"; role="alert"` |
| `shell.workbench.contribution.model.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.workbench.contribution.model.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-207-001: Workbench Contribution Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-207-002: Missing items `IR-03, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-207-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-207-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model.md` plus row `IRT-207` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-207`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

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
| GF-IRT-207-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Spec amendment — Settings tab contributions — 2026-05-21

Workbench contributions may register settings tabs only through the Settings contribution boundary in [[ApplicationShell/SemanticShell/03-architecture/settings-contribution-model]]. The previous optional `registerSettings?(registry: SettingsRegistry): void` hook is now constrained as follows:

```ts
type WorkbenchContribution = {
  // existing registrations omitted
  registerSettingsTabs?(registry: SettingsRegistry): void
}
```

Rules:

- `registerSettingsTabs` contributes `SettingsTabContribution` models, not React components.
- Settings tabs are rendered only by the shell Settings surface in [[ApplicationShell/SemanticShell/05-frontend/settings-modal]].
- Products may contribute preference/configuration tabs; they may not contribute ActivityBar activities, ExplorerPane trees, CRUD pages, raw forms, or raw native controls through Settings.
- Product settings tabs must declare persistence, visibility, validation, controls, dirty-state, and verification metadata before implementation.
- The generic workbench shell must not hardcode client-specific tab ids; clients register them.
- A contribution that needs operational data management must register an activity/editor surface instead of a Settings tab.

Acceptance additions:

- [ ] A product-contributed settings tab appears in Settings only through `SettingsRegistry`.
- [ ] Removing a product contribution removes its settings tab without leaving broken active-tab state.
- [ ] User/admin CRUD tabs are rejected unless an explicit successor settings exception spec exists.

## Spec amendment — User Management tab contributions — 2026-05-21

Workbench/product contributions may provide product-specific User Management tabs only through the shell user-management tab registry described in [[ApplicationShell/SemanticShell/03-architecture/user-management-model]].

Rules:

- Contributions may add access-matrix, audit, policy, or entitlement tabs.
- Contributions may not own the built-in Users tab or base user CRUD.
- Contributions may not place User Management in their ActivityBar, ExplorerPane, or Settings registrations.
- Product access matrix tabs fail independently and must not break shell user CRUD.
