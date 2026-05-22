---
id: settings-contribution-model
status: draft
kind: architecture
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/settings-modal.md
  - ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - Settings surface host implemented
  - OverlayHost stack implemented
  - Tabs primitive implemented
---

# Settings Contribution Model

## Purpose

Define how SemanticShell and client products contribute settings tabs to a single shell-owned Settings surface.

This model amends the previous shell-only Appearance scope. It allows product/client settings tabs, but it does **not** allow products to turn Settings into an activity, explorer tree, CRUD workbench, or detached product-local modal.

## Boundary decision

```text
Settings entrypoint: ActivityBar settings button or shell command
Shell placement: OverlayHost -> SettingsSurface
Visual composition: shell Dialog/Surface + shell Tabs primitive backed by shadcn/Radix Tabs
Contribution ownership: products declare settings tab models and persistence adapters
Rendering ownership: SemanticShell renders tabs, controls, validation, dirty state, and save/reset controls
```

Settings are preferences/configuration surfaces. They are not operational data-management surfaces.

### Allowed settings contribution examples

| Contribution kind | Allowed? | Reason |
|---|---:|---|
| Appearance/theme/density preferences | yes | Shell-owned preferences. |
| Product provider defaults | yes | Client configuration that changes future behavior. |
| Product feature flags exposed as preferences | yes, if backed by explicit product setting schema | Preference scope. |
| Runtime default selection policy | yes, if it is a preference and not a live runtime operation | Configuration scope. |
| User/admin CRUD | no | Base user management is shell-owned TopBar/OverlayHost UI, not Settings and not a product activity. Product-specific access-matrix extensions belong to the shell User Management contribution model, not Settings. |
| Connection credential editing | no by default | Operational/secret management belongs in Connections. |
| Metadata import execution | no | Blocking command flow belongs in EditorArea/OperationDialog/Panel. |

A product may add a settings tab only when the tab has a declared settings schema, persistence boundary, permission predicate, controls manifest, validation behavior, and acceptance tests.

## Contribution API

```ts
type SettingsTabContribution = {
  id: string
  label: string
  icon?: string
  owner: 'shell' | 'client' | 'plugin'
  order?: number
  category?: 'appearance' | 'workspace' | 'product' | 'integration' | 'advanced'
  visibleWhen?: SettingsVisibilityPredicate
  disabledReason?: string
  description?: string
  applyMode: 'immediate' | 'draft'
  sections: SettingsSectionModel[]
  persistence: SettingsPersistenceModel
  validation?: SettingsValidationModel
  telemetry?: SettingsTelemetryModel
}

type SettingsSectionModel = {
  id: string
  title: string
  description?: string
  controls: SettingsControlModel[]
}

type SettingsControlModel =
  | SettingsSegmentedControl
  | SettingsSelectControl
  | SettingsSwitchControl
  | SettingsStepperControl
  | SettingsTextInputControl
  | SettingsNumberInputControl
  | SettingsSwatchGroupControl
  | SettingsActionControl
  | SettingsReadonlyStatus
```

### Registry behavior

- `SettingsRegistry.registerTab(tab)` registers one tab contribution.
- Tab ids are globally unique and stable.
- Duplicate tab ids fail registration before the Settings surface opens.
- Tabs sort by `order`, then `label`, then `id`.
- The shell built-in Appearance tab uses id `shell.settings.appearance` and must remain first unless a future shell spec changes ordering.
- Invisible tabs are omitted from the tab list.
- Disabled tabs remain visible only when the disabled reason is useful to the user and not a permission leak.
- Product tabs must not import or render raw React controls in the active implementation path; they contribute models/adapters consumed by the shell Settings surface.

## Persistence model

| Field | Required behavior |
|---|---|
| `persistence.scope` | `local`, `session`, `user`, `workspace`, or `server`. |
| `persistence.key` | Stable key such as `semantic-shell.appearance.v1` or `leumitdb.settings.runtime.v1`. |
| `persistence.load` | Reads current values before rendering the tab content. |
| `persistence.save` | Writes valid settings when apply mode requires save. |
| `persistence.reset` | Restores tab defaults without touching other tabs. |
| `persistence.redact` | Removes secrets or non-displayable values from logs, telemetry, and Panel output. |

Immediate settings update their visible state as the control changes. Draft settings update a tab-local draft, show dirty state, and require explicit Save.

## Validation model

- Every control has a stable `settingKey` and declared value type.
- Client validation runs before save and on blur for field controls.
- Server-backed validation may run for `server` persistence scope.
- Invalid controls display an inline message and a tab-level validation summary.
- Failed save keeps draft values, surfaces the error inline, and does not corrupt previously saved state.
- Permission errors hide or disable the tab according to `visibleWhen`; direct forced tab activation renders a forbidden state.

## State ownership

| State | Owner |
|---|---|
| Active settings tab | Shell overlay/settings store. |
| Open/closed Settings surface | OverlayHost stack. |
| Unsaved draft values | SettingsSurface per-tab state. |
| Saved preference values | Tab persistence owner. |
| Product setting schema | Product contribution owner. |
| Control rendering and keyboard behavior | SemanticShell primitive wrappers. |
| Operation progress for server-backed saves | OverlayHost/OperationDialog or inline save state, depending on duration. |

## Disallowed implementation shortcuts

- No document-level click listener may be the primary Settings opener.
- No Settings tab may be a standalone ActivityBar item.
- No Settings tab may appear in ExplorerPane.
- No product settings tab may render raw native controls or raw package imports outside shell wrappers.
- No closed dialog/popover may leave a pointer-blocking overlay mounted.
- No tab may persist a value with a different key than its declared settings schema.
- No user-management CRUD tab may be registered in Settings. A successor may add product-specific access-matrix tabs only through the shell User Management contribution model, not through Settings.

## Acceptance criteria

- [ ] Settings tabs are registered through `SettingsRegistry`, not hardcoded inside a product component.
- [ ] Shell Appearance tab remains available and first.
- [ ] Product/client tabs can be contributed declaratively with permission, validation, persistence, dirty-state, and selector metadata.
- [ ] Settings remains an OverlayHost surface, not an activity or explorer node.
- [ ] User/admin CRUD remains outside Settings with no product exception path; connection credential editing remains outside Settings unless a future settings-specific spec creates a credential-preference exception.
- [ ] Closed dialogs/tabs do not block shell interaction.

## Verification steps

1. Register shell-only settings and verify only Appearance appears.
2. Register one client tab and verify tab order, icon/label, disabled/visible state, and selection persistence.
3. Verify immediate and draft apply modes independently.
4. Verify invalid values show inline errors and prevent save.
5. Verify closing Settings restores focus and no invisible overlay blocks ActivityBar/Explorer/Editor/Panel after close.
6. Verify policy/lint rejects product-local raw settings UI and any unapproved user-management Settings tab.

## Boundary correction — User Management is separate — 2026-05-21

User Management is not a Settings contribution. Base user administration is first-class SemanticShell UI and backend machinery described in [[ApplicationShell/SemanticShell/03-architecture/user-management-model]].

Future product-specific access matrices belong in User Management contributed tabs, not Settings tabs, unless the tab is truly a preference/configuration setting rather than principal/access administration.
