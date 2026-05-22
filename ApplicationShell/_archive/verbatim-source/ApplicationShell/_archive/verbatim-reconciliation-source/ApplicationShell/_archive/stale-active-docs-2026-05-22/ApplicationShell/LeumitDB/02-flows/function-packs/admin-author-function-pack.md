---
id: leumitdb-flow-admin-author-function-pack
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
  - ApplicationShell/LeumitDB/06-backend/function-packs/spec.md
testingDeps:
  - SemanticShell code editor host implemented
  - LeumitDB admin user fixture
  - Function Pack backend implemented
---

# Admin Author Function Pack

## Purpose

Concrete admin flow for creating, compiling, publishing, and using a Java function pack.

## Flow

```mermaid
flowchart TD
  A[Admin logs in] --> B[ActivityBar: Function Packs]
  B --> C[ExplorerPane: select or create functionPack]
  C --> D[EditorArea: functionPack.form]
  D --> E[Create/open functionSourceFile]
  E --> F[EditorArea: functionSource.code]
  F --> G[Save]
  G --> H[Compile]
  H -->|compile issues| I[Editor-top red banner + code range highlights + OperationDialog log]
  I --> F
  H -->|success| J[functionPack.form shows exported functions]
  J --> K[Publish]
  K --> L[Published version available to VDB SQL completion]
  L --> M[VDB compile pins functionPackVersionId]
```

## UI path

```text
ActivityBar
→ Function Packs activity
→ ExplorerPane function pack tree
→ select functionPack node
→ EditorArea opens functionPack.form
→ select functionSourceFile node
→ EditorArea opens functionSource.code
```

## Checks

- Regular user does not see Function Packs activity.
- Admin can save Java source and compile.
- Compile failure shows an editor-top blocking banner, code range highlights, and operation log output.
- Publish succeeds only after a compiled version exists.
- VDB compile stores the selected published function pack version id.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-010`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.admin.author.function.pack.open` | Admin Author Function Pack | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.admin.author.function.pack.open` | `data-testid="leumitdb.admin.author.function.pack.open"; aria-label="Open Admin Author Function Pack"` |
| `leumitdb.admin.author.function.pack.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.admin.author.function.pack.refresh` | `data-testid="leumitdb.admin.author.function.pack.refresh"` |
| `leumitdb.admin.author.function.pack.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.admin.author.function.pack.filter.local` | `data-testid="leumitdb.admin.author.function.pack.search"` |
| `leumitdb.admin.author.function.pack.list` | Admin Author Function Pack list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.admin.author.function.pack.select` | `data-testid="leumitdb.admin.author.function.pack.list"; role="tree" or role="table"` |
| `leumitdb.admin.author.function.pack.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.admin.author.function.pack.apply` | `data-testid="leumitdb.admin.author.function.pack.primary"` |
| `leumitdb.admin.author.function.pack.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.admin.author.function.pack.select` | `data-testid="leumitdb.admin.author.function.pack.details"` |
| `leumitdb.admin.author.function.pack.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.admin.author.function.pack.cancel` | `data-testid="leumitdb.admin.author.function.pack.cancel"` |
| `leumitdb.admin.author.function.pack.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.admin.author.function.pack.submit` | `data-testid="leumitdb.admin.author.function.pack.submit"` |
| `leumitdb.admin.author.function.pack.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.admin.author.function.pack.error"; role="alert"` |
| `leumitdb.admin.author.function.pack.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.admin.author.function.pack.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.admin.author.function.pack.open` | ActivityBar/Explorer/menu selection | `AdminAuthorFunctionPackContribution.open` | `local shell selection` | `none` | `AdminAuthorFunctionPackViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.admin.author.function.pack.refresh` | Refresh button or initial load | `AdminAuthorFunctionPackApi.refresh` | `GET /api/leumitdb/admin-author-function-pack` | `query params from filter state` | `AdminAuthorFunctionPackView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.admin.author.function.pack.validate` | Field blur, form submit, or explicit validate command | `AdminAuthorFunctionPackApi.validate` | `POST /api/leumitdb/admin-author-function-pack/validate or backend validation service` | `AdminAuthorFunctionPackRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.admin.author.function.pack.apply` | Primary action / Apply / Save / Compile | `AdminAuthorFunctionPackApi.apply` | `POST /api/leumitdb/admin-author-function-pack` | `AdminAuthorFunctionPackRequest` | `AdminAuthorFunctionPackResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.admin.author.function.pack.cancel` | Cancel button or Escape | `AdminAuthorFunctionPackDialog.cancel` | `local UI-only` | `none` | `AdminAuthorFunctionPackViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `admin.author.function.pack.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `admin.author.function.pack.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `admin.author.function.pack.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `admin.author.function.pack.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `admin.author.function.pack.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-010-001: Admin Author Function Pack has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-010-002: Missing items `IR-03, IR-04, IR-07, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-010-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-010-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/function-packs/admin-author-function-pack.md` plus row `IRT-010` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-010`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/function-packs` | [[ApplicationShell/LeumitDB/04-contracts/function-packs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]] | requirements input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack-version.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/invalid-user-authored.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/contract-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/executable-checks]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/gap-closure-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-010-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-010-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-010-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-010-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-010-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
