---
id: ui-binding-enforcement
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
testingDeps:
  - lint rule runner implemented
  - sample generated surface exists
  - sample custom renderer exists
---

# UI Binding Enforcement

UI binding rules must be lintable.

The abstraction is not sufficient unless invalid renderer code fails checks.

## Import zones

| Zone | Allowed imports | Forbidden imports |
|---|---|---|
| Shell primitive wrappers | React, Radix/shadcn packages, shell theme utilities | product feature modules |
| Generated surfaces | React, shell UI wrappers, generated contract types, shell command dispatcher, shell diagnostics types | raw fetch clients, raw Radix/shadcn packages, product theme files, shell layout internals, direct stores |
| Custom render adapters | React, shell UI wrappers, generated contract types, renderer-local helpers | raw fetch clients, raw Radix/shadcn packages, product theme files, shell layout internals, direct stores, arbitrary modal/toast hosts |
| Product contributions | contribution contracts, generated API/client bindings, shell registries | shell layout internals, raw primitive packages in normal surface definitions |

## Lint failures

These are failures:

- generated/custom surface imports a raw fetch client;
- generated/custom surface imports raw Radix/shadcn package primitives;
- generated/custom surface imports shell layout internals;
- generated/custom surface imports a direct shell store instead of approved shell context/services;
- generated/custom surface imports or creates its own theme provider;
- generated/custom surface imports or creates an arbitrary modal/toast host;
- generated/custom surface renders a command button without a declared command id;
- generated/custom surface performs backend mutation outside command dispatch;
- graph gesture creates a backend-changing action without declared command mapping;
- table column lacks a declared value path;
- validation target cannot map to a declared surface target.

## Allowed custom renderer boundary

A custom render adapter receives constrained props:

```ts
type CustomRendererProps<TData = unknown> = {
  data: TData
  selection: PrimarySelection | null
  secondarySelection?: SecondarySelection | null
  dimensions: { width: number; height: number }
  diagnostics: ValidationIssue[]
  commandDispatcher: CommandDispatcher
  shellContext: RendererShellContext
}
```

The renderer may emit:

- secondary selection changes;
- command requests;
- local UI events;
- declared surface changes.

It may not directly fetch or mutate backend state.

## Fixture classification

UI binding examples and lint snippets are checker fixtures. They prove that invalid renderer code fails static checks; they do not seed product runtime data and do not satisfy LeumitDB no-mock fixture readiness. Product runtime fixture readiness is tracked in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

## Test requirements

Required checks:

```text
TEST-shell-direct-fetch-lint
TEST-shell-raw-primitive-import-lint
TEST-shell-undeclared-command-lint
TEST-shell-custom-renderer-forbidden-imports
TEST-shell-graph-gesture-command-mapping
TEST-shell-table-column-value-paths
TEST-shell-validation-target-resolution
```

## Rules

- Enforcement applies to generated surfaces and custom render adapters.
- Shell primitive wrappers are the only normal place for raw primitive package imports.
- Exceptions require explicit allowlist entry and reason.

## Purpose

Define lintable enforcement for UI binding boundaries.

## Owner

SemanticShell.

## State

No runtime state. Enforcement runs in lint/test tooling.

## Contracts

[[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] and [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]].

## UI behavior

This spec does not render UI directly.

## Failure behavior

A failed check blocks merge/release for the affected implementation scope.

## Checks

The bullets above are the required checks for this file.


## Executable style boundary

Style and UI import boundaries are checked by `ApplicationShell/frontend/scripts/validate-style-boundaries.mjs`. See [[ApplicationShell/SemanticShell/08-quality/style-enforcement]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-270`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone product route; this is mounted by the host product through `AppShell` contribution registration. |
| ActivityBar item | Host activity selects `shell.platform` only when a contribution declares this slice. |
| ExplorerPane group/node | Explorer group `Platform` owns navigation nodes for `ui.binding.enforcement` when the slice is visible. |
| EditorArea surface id | `semanticshell.ui.binding.enforcement.surface`. |
| SecondarySideBar behavior | Shows selected-object details when the slice publishes secondary selection; otherwise shows empty guidance. |
| Panel behavior | Shows command result, validation result, or log output routed by the command runtime. |
| OverlayHost/dialog/toast behavior | Blocking commands use `OperationDialog`; non-blocking status uses toast or Panel. |
| Current-user/session prerequisite | Inherited from the host product; SemanticShell does not create product login. |
| Role visibility | Contribution decides visibility; shell hides activities whose contribution predicate is false. |
| Unauthenticated behavior | Inherited from host product before SemanticShell mounts. |
| Forbidden behavior | Shell renders disabled/forbidden contribution state without mounting product internals. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.ui.binding.enforcement.open` | UI Binding Enforcement | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.ui.binding.enforcement.open` | `data-testid="shell.ui.binding.enforcement.open"; aria-label="Open UI Binding Enforcement"` |
| `shell.ui.binding.enforcement.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.ui.binding.enforcement.refresh` | `data-testid="shell.ui.binding.enforcement.refresh"` |
| `shell.ui.binding.enforcement.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.ui.binding.enforcement.filter.local` | `data-testid="shell.ui.binding.enforcement.search"` |
| `shell.ui.binding.enforcement.list` | UI Binding Enforcement list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.ui.binding.enforcement.select` | `data-testid="shell.ui.binding.enforcement.list"; role="tree" or role="table"` |
| `shell.ui.binding.enforcement.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.ui.binding.enforcement.apply` | `data-testid="shell.ui.binding.enforcement.primary"` |
| `shell.ui.binding.enforcement.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.ui.binding.enforcement.select` | `data-testid="shell.ui.binding.enforcement.details"` |
| `shell.ui.binding.enforcement.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.ui.binding.enforcement.cancel` | `data-testid="shell.ui.binding.enforcement.cancel"` |
| `shell.ui.binding.enforcement.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.ui.binding.enforcement.submit` | `data-testid="shell.ui.binding.enforcement.submit"` |
| `shell.ui.binding.enforcement.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.ui.binding.enforcement.error"; role="alert"` |
| `shell.ui.binding.enforcement.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.ui.binding.enforcement.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-270-001: UI Binding Enforcement has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-270-002: Missing items `IR-02, IR-03, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-270-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-270-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md` plus row `IRT-270` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-270`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/ui-binding-contract` | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements]] | requirements input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/schemas/ui-binding.schema.json]] | schema input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.invalid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.valid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/traceability-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-270-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-270-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
