---
id: operation-overlay-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract.md
testingDeps:
  - OverlayHost implemented
  - OperationDialog implemented
  - command runtime streams operation events
---

# Operation Overlay Contract

This entry note points to the cold-ready-ish contract pack for product-neutral blocking operation overlay behavior.

Pack: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec|Operation Overlay Contract Pack]]

## Core model

Operation overlay is the contract behind [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|OperationDialog]]. It is used when a command or surface operation must block conflicting UI interaction while it runs.

A command may request operation overlay behavior in its declaration or result. Contributions declare the request schema and stream operation events; they do not supply custom dialog React.

## UI behavior rules

- While `running = true` and `closePolicy = blocked-while-running`, background interaction is blocked, Close is disabled, conflicting commands are disabled, and progress/logs continue updating.
- When a terminal event arrives, Close becomes enabled.
- Success or failure remains visible until user close unless `successAutoClose.delayMs` is set on success.
- Logs are visible diagnostic text and must not include secrets or raw credential payloads.
- Use Panel for persistent logs/results after the dialog closes.

## Pack artifacts

- Schemas: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-request.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-state.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-event.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-progress.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-log-entry.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-dialog-action.schema.json]]
- Event catalog: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/events/operation-overlay-events.yaml]]
- Examples: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-request.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-request.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-event.json]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-event.json]]
- Tests: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/contract-tests|contract-tests]]
- Codegen targets: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files|target-files]]
- Open gaps: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/open-gaps|open-gaps]]

## Related contracts

- [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-223`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.operation.overlay.contract.open` | Operation Overlay Contract | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.operation.overlay.contract.open` | `data-testid="shell.operation.overlay.contract.open"; aria-label="Open Operation Overlay Contract"` |
| `shell.operation.overlay.contract.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.operation.overlay.contract.refresh` | `data-testid="shell.operation.overlay.contract.refresh"` |
| `shell.operation.overlay.contract.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.operation.overlay.contract.filter.local` | `data-testid="shell.operation.overlay.contract.search"` |
| `shell.operation.overlay.contract.list` | Operation Overlay Contract list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.operation.overlay.contract.select` | `data-testid="shell.operation.overlay.contract.list"; role="tree" or role="table"` |
| `shell.operation.overlay.contract.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.operation.overlay.contract.apply` | `data-testid="shell.operation.overlay.contract.primary"` |
| `shell.operation.overlay.contract.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.operation.overlay.contract.select` | `data-testid="shell.operation.overlay.contract.details"` |
| `shell.operation.overlay.contract.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.operation.overlay.contract.cancel` | `data-testid="shell.operation.overlay.contract.cancel"` |
| `shell.operation.overlay.contract.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.operation.overlay.contract.submit` | `data-testid="shell.operation.overlay.contract.submit"` |
| `shell.operation.overlay.contract.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.operation.overlay.contract.error"; role="alert"` |
| `shell.operation.overlay.contract.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.operation.overlay.contract.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.operation.overlay.contract.open` | ActivityBar/Explorer/menu selection | `OperationOverlayContractContribution.open` | `local shell selection` | `none` | `OperationOverlayContractViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.operation.overlay.contract.refresh` | Refresh button or initial load | `OperationOverlayContractApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `OperationOverlayContractView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.operation.overlay.contract.validate` | Field blur, form submit, or explicit validate command | `OperationOverlayContractApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `OperationOverlayContractCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.operation.overlay.contract.apply` | Primary action / Apply / Save / Compile | `OperationOverlayContractApi.apply` | `POST SemanticShell command runtime service` | `OperationOverlayContractCommandInput` | `OperationOverlayContractCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.operation.overlay.contract.cancel` | Cancel button or Escape | `OperationOverlayContractDialog.cancel` | `local UI-only` | `none` | `OperationOverlayContractViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `operation.overlay.contract.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `operation.overlay.contract.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `operation.overlay.contract.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `operation.overlay.contract.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `operation.overlay.contract.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-223-001: Operation Overlay Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-223-002: Missing items `IR-03, IR-04, IR-07, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-223-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-223-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md` plus row `IRT-223` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-223`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/operation-overlay-contract` | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/requirements]] | requirements input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-dialog-action.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-log-entry.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-event.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-request.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-state.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-progress.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/events/operation-overlay-events.yaml]] | event catalog input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-event.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-request.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-event.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-request.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/contract-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/traceability-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-223-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-223-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-223-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-223-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
