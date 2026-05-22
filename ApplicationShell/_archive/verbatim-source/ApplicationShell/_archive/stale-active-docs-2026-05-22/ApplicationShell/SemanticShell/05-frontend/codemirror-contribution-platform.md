---
id: semantic-shell-codemirror-contribution-platform
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/editor-platform
---

# CodeMirror Contribution Platform

SemanticShell implements CodeMirror as a contribution platform, not as a product-specific SQL or Java editor.

## Ownership

- SemanticShell frontend owns generic CodeMirror lifecycle, profile and module registration, no-op providers, theme, diagnostics, completion, hover, bidi policy, protected ranges, test harnesses, and stale-response protection.
- SemanticShell backend packs define provider contracts and client integration templates.
- Optional modules own concrete language/domain behavior: SQL, Calcite, Java, Gauge, normalized HTML, DSL/Lezer, repo-source, and collaboration.
- Client products own backend truth, permissions, persistence, Calcite catalogs, classpath scanning, compilation, and execution.

## No-op rule

Missing profile, module, completion provider, diagnostics provider, hover provider, or backend adapter must fall back to deterministic no-op behavior. The editor surface remains usable as text when allowed by read-only state.

## Custom Java functions in Calcite completion

The Calcite optional module consumes backend-provided function descriptors for authored Java functions available on the backend classpath. SemanticShell core treats these as completion options. Client backends decide which functions are visible to a principal and virtual catalog.

## Pack coverage

The implementation plan [[ApplicationShell/docs/superpowers/plans/2026-05-20-semanticshell-codemirror-contribution-platform]] maps all CodeMirror and Calcite/Avatica implementation-pack areas to generic core, backend pack, or optional module deliverables.


## CodeMirror implementation pack coverage

| Pack area | SemanticShell landing zone |
|---|---|
| Editor lifecycle/state/view | Generic frontend core `SemanticCodeMirrorHost` and editor profiles. |
| Autocomplete/lint/hover | Generic registries and bridges with optional backend providers. |
| SQL, Java, Gauge, HTML, DSL/Lezer | Optional modules under `SemanticShell/modules/editor-*`. |
| Collaboration and repo source | Optional disabled-by-default modules with authorization/provider boundaries. |
| Bidi, protected ranges, test harnesses | Generic frontend core policies and tests. |

## Calcite and Avatica implementation pack coverage

| Pack area | SemanticShell landing zone |
|---|---|
| Calcite SQL context | Optional `editor-calcite` context schema and provider input. |
| Avatica/backend provider access | Reusable backend provider pack for client backend integration. |
| Authored Java functions | Backend classpath scanner/catalog templates plus Calcite completion descriptors. |
| Permission filtering | Client backend pack responsibility; frontend consumes only visible descriptors. |
| Product truth | Never in SemanticShell core; clients publish bounded providers. |

## Complete UI component specification — 2026-05-20

### Component identity

| Item | Value |
|---|---|
| Component name | `SemanticCodeMirrorHost` |
| Component type | shell editor surface host and contribution platform |
| Atomic Design level | organism/surface host |
| Owner/status | SemanticShell / draft |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]], [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone route. Product surfaces select an editor surface binding. |
| ActivityBar | No direct entry. |
| ExplorerPane | Product node selection may open an editor binding. |
| EditorArea | Renders CodeMirror editor host inside shell editor surface. |
| SecondarySideBar | Receives diagnostics, hover, selection, and command details when declared. |
| Panel | Receives command output and validation summaries when declared by consuming surface. |
| OverlayHost | Used only for explicit command dialogs, not for editor chrome. |
| Role visibility | Consuming product surface controls read/write permissions. |

### Wireframe

```text
EditorArea: Code editor surface
┌──────────────────────────────────────────────────────────────────────────────┐
│ Toolbar: [Profile] [Format] [Validate] [Run/Preview when declared] [Read only]│
├──────────────────────────────────────────────────────────────────────────────┤
│ Gutter │ CodeMirror document text, selections, diagnostics, completions       │
│        │ hover tooltips and protected ranges rendered by shell editor host    │
├──────────────────────────────────────────────────────────────────────────────┤
│ Status: language profile, dirty/read-only state, provider/no-op state         │
└──────────────────────────────────────────────────────────────────────────────┘
SecondarySideBar: selected diagnostic/hover/help
Panel: command output, validation output, provider logs
```

### Visual anatomy

| Region | Required content |
|---|---|
| Toolbar | Profile/language identity, command buttons declared by consuming surface, read-only state. |
| Editor viewport | CodeMirror view, gutters, selections, diagnostics, completion UI, hover UI, protected range styling. |
| Status row | Provider state, dirty/read-only indicator, current profile, safe stale-response notice. |
| Secondary detail | Diagnostic/hover/help detail for current selection. |
| Panel output | Command output and validation summaries from consuming commands. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `codemirror.profile` | Editor profile | select/dropdown | code | Toolbar | Shows selected language/profile and allows switching only when surface permits. | Multiple profiles allowed. | Single fixed profile. | `editor.profile.select` | Standard select keys | `data-testid="codemirror.profile"` |
| `codemirror.format` | Format | button | wand | Toolbar | Runs declared formatter provider. | Formatter provider available and document writable. | Read-only or no formatter provider. | formatter provider contract | Enter/Space | `data-testid="codemirror.format"` |
| `codemirror.validate` | Validate | button | check | Toolbar | Runs diagnostics provider or consuming validation command. | Diagnostics provider or validation command available. | No provider registered. | diagnostics provider or command dispatcher | Enter/Space | `data-testid="codemirror.validate"` |
| `codemirror.runPreview` | Run preview | button | play | Toolbar | Dispatches consuming preview/run command. | Command declared and enabled. | Command disabled reason from consuming surface. | CommandDispatcher | Enter/Space | `data-testid="codemirror.runPreview"` |
| `codemirror.editor` | Code editor | CodeMirror view | none | Editor viewport | Edits text, selections, completion, hover, diagnostics, protected ranges. | Surface writable. | Read-only state or permission denied. | CodeMirror state transaction bridge | Standard editor keys | `role="textbox"`; `data-testid="codemirror.editor"` |
| `codemirror.completion` | Completion | popup | sparkles | Editor viewport | Shows completion options from registered provider. | Completion provider returns options. | No provider or no options. | completion provider contract | Arrow keys, Enter, Escape | `data-testid="codemirror.completion"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `codemirror.diagnostics` | severity | Severity | status | diagnostic severity | semantic badge | sort by severity | selects diagnostic detail | empty state says no diagnostics |
| `codemirror.diagnostics` | message | Message | none | diagnostic message | safe text | text filter when rendered as list | selects range | empty state says no diagnostics |
| `codemirror.completions` | label | Completion | sparkles | completion label | highlighted match | filter by typed prefix | inserts completion | no popup when empty |
| `codemirror.protectedRanges` | range | Protected range | lock | protected range model | line/column span | no sort | blocks edit and shows reason | absent when none |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `codemirror.hoverPopover` | Hover over token | Hover information | Provider content, copy when allowed | Content region | Pointer leave/Escape closes | hover provider contract |
| `codemirror.completionPopup` | Completion trigger | Completions | Completion items | First selected item | Escape closes without edit | completion provider contract |
| `codemirror.commandDialog` | Consuming command requiring payload | Command-specific | Declared fields, Cancel, Submit | First field | Escape/cancel closes and preserves editor text | OverlayHost command dialog |

### State ownership

| State | Owner |
|---|---|
| Document text and selection | CodeMirror editor state owned by SemanticShell host. |
| Dirty/read-only state | Shell editor surface state from consuming binding. |
| Diagnostics/completion/hover data | Provider registry plus stale-response guard. |
| Product permissions and persistence | Consuming product backend and surface contract. |
| Command output | CommandDispatcher and Panel. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| `editor.profile.select` | local profile registry | Editor extensions reconfigure safely | Disabled profile reason shown |
| `formatter.run` | formatter provider | Text transaction applies if writable | Inline/provider error and no partial overwrite |
| `diagnostics.run` | diagnostics provider | Diagnostic list and gutter markers update | Safe provider error state; previous diagnostics marked stale |
| `completion.request` | completion provider | Popup renders options | No-op popup absence or safe error notice |
| consuming preview/run command | CommandDispatcher | Panel/secondary output updates | Command failure appears in Panel/OperationDialog |

### Validation and security

| Concern | Required behavior |
|---|---|
| Product boundary | Product code provides providers and commands; it does not own shell editor lifecycle. |
| No-op safety | Missing providers produce deterministic no-op behavior. |
| Stale responses | Provider response ids prevent stale diagnostics/completions from overwriting current document state. |
| Secrets | Providers must not expose credentials or session ids in diagnostics, completions, hover, or logs. |
| Read-only | Protected ranges and read-only surfaces block mutations before persistence calls. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| Editor label | Host supplies accessible name from surface title/profile. |
| Toolbar | Buttons/selects keyboard reachable before editor viewport. |
| Diagnostics | Severity and line/column announced in detail region. |
| Popovers | Completion and hover support Escape and focus-safe dismissal. |
| Read-only | Read-only state announced and visible. |

### Design tokens and styling

| Token/primitive | Required use |
|---|---|
| Editor theme | SemanticShell CodeMirror theme derived from shell tokens. |
| Focus | Shell focus ring tokens on toolbar and editor host. |
| Diagnostics | Semantic severity tokens. |
| Protected ranges | Shell warning/lock styling. |
| Density | Shell density setting affects toolbar and status row, not text metrics unless editor font size changes. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Editor provider contract | [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec]] |
| Code editor surface contract | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] |
| Editor hosts | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] |
| Implementation plan | [[ApplicationShell/docs/superpowers/plans/2026-05-20-semanticshell-codemirror-contribution-platform]] |

### Acceptance criteria

- [ ] CodeMirror lifecycle, state, theme, diagnostics, completion, hover, and protected ranges are shell-owned.
- [ ] Missing providers fall back to deterministic no-op behavior.
- [ ] Product modules contribute language/domain behavior only through provider contracts.
- [ ] Read-only and protected-range state prevents mutation before backend persistence.
- [ ] Diagnostics, completions, hover, and command output never expose credentials or session ids.

### Verification steps

1. Render a consuming editor surface and verify toolbar, editor viewport, status row, SecondarySideBar, and Panel placements.
2. Register no providers and verify no-op behavior keeps text editing usable when writable.
3. Register diagnostics/completion/hover providers and verify stale responses cannot overwrite newer document state.
4. Verify read-only and protected ranges block editor transactions and expose disabled reasons.
5. Run typecheck, lint, unit tests, and provider contract tests named by the implementation packet.

## Required generated files manifest — 2026-05-20

| Required implementation file | Owner | Depends on | Changes when |
|---|---|---|---|
| `ApplicationShell/frontend/src/semantic-shell/editor-platform/SemanticCodeMirrorHost.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform]] | Host layout, lifecycle, or editor shell placement changes. |
| `ApplicationShell/frontend/src/semantic-shell/editor-platform/editorProfiles.ts` | SemanticShell | [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec]] | Profile registry or extension rules change. |
| `ApplicationShell/frontend/src/semantic-shell/editor-platform/providers.ts` | SemanticShell | [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec]] | Diagnostics/completion/hover provider contract changes. |
| `ApplicationShell/frontend/src/semantic-shell/editor-platform/SemanticCodeMirrorHost.test.tsx` | SemanticShell | this spec | Host behavior, no-op, stale-response, or read-only rules change. |
