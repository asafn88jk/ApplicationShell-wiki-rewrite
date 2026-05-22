---
id: theme-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/theme-system.md
testingDeps:
  - ThemeProvider implemented
  - SettingsModal theme controls implemented
---

# Theme Contract

Theme is shell-owned UI state and CSS variable output.

## Theme state

```ts
type ThemeState = {
  colorMode: 'light' | 'dark' | 'system'
  resolvedColorMode: 'light' | 'dark'
  density: 'regular' | 'compact'
}
```

`density` is active in the first frontend slice because dense IDE-like screens need regular/compact control heights.

## Theme CSS variables

SemanticShell exposes CSS variables for shared primitives and surface hosts.

```text
--background
--foreground
--muted
--muted-foreground
--border
--input
--ring
--primary
--primary-foreground
--secondary
--secondary-foreground
--destructive
--destructive-foreground
--accent
--accent-foreground
--panel
--panel-foreground
--surface
--surface-foreground
--selection
--selection-foreground
```

## Surface theme API

```ts
type SurfaceThemeContext = {
  theme: ThemeState
  cssVariables: Record<string, string>
  density: ThemeState['density']
}
```

Surface hosts receive theme through React context and CSS variables. Contributions should not pass theme props manually through every model.

## Rules

- One central ThemeProvider.
- Theme settings live in SettingsModal.
- Theme values apply to shell regions, primitives, editor hosts, graph, code, table, form, Panel, and overlays.
- Contributions may request approved variants but not define their own theme systems.
- Product-specific colors must map to semantic variants, badges, or graph style hints.
- Raw hard-coded colors are allowed only inside narrow render adapters when no CSS variable exists; add a CSS variable when repeated.


## Contract pack

Artifacts live under [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]].

- Schemas: [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/theme-state.schema.json]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/surface-theme-context.schema.json]].
- Examples: [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.valid.json]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.invalid.json]].
- Tests/codegen: [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/contract-tests]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]].
- Unknowns are tracked in [[ApplicationShell/SemanticShell/04-contracts/theme-contract/open-gaps]].

## Purpose

Define the boundary model for Theme Contract.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Contract data is passed across the declared boundary.
- Long-lived application data stays in backend saved data or server state cache.
- UI-only flags stay in component state or shell store.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/theme-system]]

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid payloads are rejected at the boundary.
- Unknown ids, missing registrations, or unsupported kinds fail startup or command validation.
- Backend failures return typed errors; UI must not infer success from partial data.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Contract validation check: required fields, ids, and enum values are enforced.
- Startup check: references to registries, commands, surfaces, and bindings resolve.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-229`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-08 — Exact implementation file manifest | satisfied | See `IR-08` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.theme.contract.open` | Theme Contract | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.theme.contract.open` | `data-testid="shell.theme.contract.open"; aria-label="Open Theme Contract"` |
| `shell.theme.contract.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.theme.contract.refresh` | `data-testid="shell.theme.contract.refresh"` |
| `shell.theme.contract.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.theme.contract.filter.local` | `data-testid="shell.theme.contract.search"` |
| `shell.theme.contract.list` | Theme Contract list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.theme.contract.select` | `data-testid="shell.theme.contract.list"; role="tree" or role="table"` |
| `shell.theme.contract.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.theme.contract.apply` | `data-testid="shell.theme.contract.primary"` |
| `shell.theme.contract.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.theme.contract.select` | `data-testid="shell.theme.contract.details"` |
| `shell.theme.contract.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.theme.contract.cancel` | `data-testid="shell.theme.contract.cancel"` |
| `shell.theme.contract.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.theme.contract.submit` | `data-testid="shell.theme.contract.submit"` |
| `shell.theme.contract.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.theme.contract.error"; role="alert"` |
| `shell.theme.contract.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.theme.contract.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.theme.contract.open` | ActivityBar/Explorer/menu selection | `ThemeContractContribution.open` | `local shell selection` | `none` | `ThemeContractViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.theme.contract.refresh` | Refresh button or initial load | `ThemeContractApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ThemeContractView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.theme.contract.validate` | Field blur, form submit, or explicit validate command | `ThemeContractApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ThemeContractCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.theme.contract.apply` | Primary action / Apply / Save / Compile | `ThemeContractApi.apply` | `POST SemanticShell command runtime service` | `ThemeContractCommandInput` | `ThemeContractCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.theme.contract.cancel` | Cancel button or Escape | `ThemeContractDialog.cancel` | `local UI-only` | `none` | `ThemeContractViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-08 exact implementation file manifest

| FM ID | Path | Action | Owner | Purpose | Coupled files/tests | Verification |
|---|---|---|---|---|---|---|
| `FM-IRT-229-SPEC` | `ApplicationShell/SemanticShell/04-contracts/theme-contract.md` | modify | ApplicationShell | Persist this remediation section and remove unsupported readiness ambiguity. | [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]] progress, verification, code review, telemetry | `git diff --check -- ApplicationShell/SemanticShell/04-contracts/theme-contract.md` |
| `FM-IRT-229-PACKET` | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` | modify | ApplicationShell | Record row completion evidence. | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md`, `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` | `grep -n "IRT-229" ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` |

Product implementation files are not authorized by this spec-remediation packet. A successor product implementation packet must list exact implementation-repo source, test, generated, and migration files before code changes begin.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-229-001: Theme Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-229-002: Missing items `IR-03, IR-04, IR-08, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-229-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-229-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/theme-contract.md` plus row `IRT-229` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-229`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-229-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-229-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
