---
id: editor-surface-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract.md
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
testingDeps:
  - EditorArea implemented
  - at least one surface host implemented
---

# Editor Surface Contract

Defines editor surface binding metadata for generated form, table, code, and graph hosts, including declared surface variants for one selected node.

## Contract pack

- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec|Pack spec]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests|Contract tests]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files|Codegen targets]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/open-gaps|Open gaps]]

## Schemas

- `editor-surface-binding.schema.json`

## Examples

- `generated-surface.valid.json`
- `generated-surface.invalid.json`

## Rules retained from the prose contract

- SemanticShell stays product-neutral.
- Shell-owned hosts and registries remain the only owners of shell regions, shared primitives, selection routing, and command dispatch.
- Contributions declare metadata, command identifiers, validation mappings, data projections, and narrow adapter seams.
- Contract payloads are validated at the boundary before runtime registration or apply flows.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-213`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.editor.surface.contract.open` | Editor Surface Contract | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.editor.surface.contract.open` | `data-testid="shell.editor.surface.contract.open"; aria-label="Open Editor Surface Contract"` |
| `shell.editor.surface.contract.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.editor.surface.contract.refresh` | `data-testid="shell.editor.surface.contract.refresh"` |
| `shell.editor.surface.contract.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.editor.surface.contract.filter.local` | `data-testid="shell.editor.surface.contract.search"` |
| `shell.editor.surface.contract.list` | Editor Surface Contract list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.editor.surface.contract.select` | `data-testid="shell.editor.surface.contract.list"; role="tree" or role="table"` |
| `shell.editor.surface.contract.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.editor.surface.contract.apply` | `data-testid="shell.editor.surface.contract.primary"` |
| `shell.editor.surface.contract.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.editor.surface.contract.select` | `data-testid="shell.editor.surface.contract.details"` |
| `shell.editor.surface.contract.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.editor.surface.contract.cancel` | `data-testid="shell.editor.surface.contract.cancel"` |
| `shell.editor.surface.contract.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.editor.surface.contract.submit` | `data-testid="shell.editor.surface.contract.submit"` |
| `shell.editor.surface.contract.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.editor.surface.contract.error"; role="alert"` |
| `shell.editor.surface.contract.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.editor.surface.contract.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `editor.surface.contract.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `editor.surface.contract.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `editor.surface.contract.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `editor.surface.contract.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `editor.surface.contract.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md` plus row `IRT-213` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-213`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements]] | requirements input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/schemas/editor-surface-binding.schema.json]] | schema input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.invalid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.valid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-213-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-213-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
