---
id: leumitdb-function-packs-backend
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
  - ApplicationShell/LeumitDB/04-contracts/commands/spec.md
  - ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md
  - ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
  - ApplicationShell/LeumitDB/06-backend/function-packs/resources/java/java-compiler-api.md
testingDeps:
  - LeumitDB admin user fixture
  - Java compiler available in backend runtime
  - VDB compile path implemented
---

# Function Packs Backend

Function Packs are admin-authored Java source bundles compiled by the backend and published as immutable versions usable by VDB SQL.

## Purpose

Define backend behavior for Function Pack source persistence, compile, manifest extraction, publish, retire, VDB compile pinning, and runtime loading.

## Owner

- LeumitDB owns this spec.
- SemanticShell owns the CodeMirror host only.

## State

- Backend saved data owns packs, draft source files, versions, exported function manifests, and publish status.
- Operation state owns compile/publish progress and logs.
- Server state cache returns only permission-filtered views.

## Model

```text
FunctionPack
  id
  name
  displayName
  activeVersionId
  authoringScope = admin
  useVisibility = public

FunctionPackVersion
  id
  functionPackId
  versionNumber
  status: draft | compiled | published | retired
  sourceFiles
  compiledJarHash
  exportedFunctions
  createdAt
  publishedAt

ExportedFunction
  sqlName
  className
  methodName
  argSqlTypes
  returnSqlType
  deterministic
```

Published versions are immutable.

## Commands

```text
createFunctionPack
saveFunctionSource
compileFunctionPack
publishFunctionPack
retireFunctionPack
```

All commands require admin.

Regular users do not author Java. Regular users may use published functions in VDB SQL when editing a VDB they own or can edit.

## Curated resources

- [[ApplicationShell/LeumitDB/06-backend/function-packs/resources/java/java-compiler-api]]

## Services

| Service | Responsibility |
|---|---|
| `FunctionPackService` | CRUD for packs, source files, versions, publish/retire state. |
| `FunctionPackCompiler` | Java compiler invocation and normalized issue output. |
| `FunctionManifestExtractor` | Extract exported functions from approved annotations/classes. |
| `FunctionPackRuntimeRegistry` | Resolve published version jars/manifests for VDB compile/runtime. |
| `FunctionPackCommandHandler` | Command-runtime entrypoints and admin checks. |

## Compile behavior

```text
load draft source files
  -> run backend Java compiler
  -> collect compile issues as code ranges
  -> extract exported functions
  -> write compiled version artifact
  -> return compile result
```

Compile does not publish.

Compile issues route to:

```text
functionSource.code code ranges
OperationDialog log
editor-top blocking issue banner when blocking
```

No standalone issue surface is added.

## Publish behavior

```text
select compiled function pack version
  -> verify admin
  -> verify exported function manifest exists
  -> mark version published
  -> update activeVersionId
```

Publishing a new function pack version does not mutate active VDB runtimes. VDBs use published versions only after a VDB draft selects/pins them and compiles/publishes a new VDB artifact.

## VDB integration

Compiled VDB artifacts store:

```text
functionPackVersionIds
exportedFunctionRefs
```

VDB compile validates:

- selected function pack versions are published;
- referenced SQL function names exist;
- argument and return SQL types match expressions;
- function jars/manifests can be loaded by the runtime builder.

## Runtime integration

Calcite runtime loads version-pinned function packs before derived schema/view registration.

Runtime order:

```text
function pack registrations
L0 schemas/tables
L1 views
L2 views
L3 views
```

Active runtime classloaders are not mutated in place.

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPack.java` | saved pack entity | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPackVersion.java` | saved version entity | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/ExportedFunction.java` | manifest row/value | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPackService.java` | pack/source/version service | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPackCompiler.java` | Java compiler integration | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionManifestExtractor.java` | exported function extraction | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPackRuntimeRegistry.java` | runtime resolver | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/commands/FunctionPackCommandHandler.java` | command handlers | planned |

## Failure behavior

- Non-admin command returns access rejection before source load or saved-data change.
- Compile failure does not publish.
- Publish failure leaves the previous active function pack version in place.
- Compile logs and issues never include passwords or session ids.

## Checks

- Admin can create, save, compile, publish, and retire a function pack.
- Regular user cannot save, compile, publish, or retire.
- Compile failure returns code-range issues and no published version.
- Published function pack version is immutable.
- VDB compile pins selected published function pack version ids.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-105`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | Function Packs Backend | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Function Packs Backend"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Function Packs Backend list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | ActivityBar/Explorer/menu selection | `SpecContribution.open` | `local shell selection` | `none` | `SpecViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.spec.refresh` | Refresh button or initial load | `SpecApi.refresh` | `GET /api/leumitdb/spec` | `query params from filter state` | `SpecView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.spec.validate` | Field blur, form submit, or explicit validate command | `SpecApi.validate` | `POST /api/leumitdb/spec/validate or backend validation service` | `SpecRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.spec.apply` | Primary action / Apply / Save / Compile | `SpecApi.apply` | `POST /api/leumitdb/spec` | `SpecRequest` | `SpecResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.spec.cancel` | Cancel button or Escape | `SpecDialog.cancel` | `local UI-only` | `none` | `SpecViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-105-001: Function Packs Backend has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-105-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-105-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-105-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/function-packs/spec.md` plus row `IRT-105` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-105`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/function-packs` | [[ApplicationShell/LeumitDB/04-contracts/function-packs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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
| [[ApplicationShell/LeumitDB/04-contracts/commands/requirements]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-request.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-result.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/selection-ref.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/invalid-command-id.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-rejected-result.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/executable-checks]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/gap-closure-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-105-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-006 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-105-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
