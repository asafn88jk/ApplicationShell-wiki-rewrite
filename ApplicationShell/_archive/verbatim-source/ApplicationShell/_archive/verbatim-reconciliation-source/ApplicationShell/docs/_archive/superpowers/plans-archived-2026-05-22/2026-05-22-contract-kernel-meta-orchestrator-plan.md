# Contract Kernel Full Implementation Meta-Orchestrator Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the Contract Kernel, every SemanticShell/LeumitDB contract pack, and the canonical `ApplicationShell/docs/specs` module/package contract ownership surfaces with explicit evidence and per-contract guardrails so implemented means mechanically proven, not claimed.

**Architecture:** Build a contract-first pipeline in `implementations/leumitdb`: spec contracts are mirrored into repo-local source packs, normalized into strict runtime JSON, validated by one CLI, code-generated into TypeScript/Java bindings, loaded by backend/frontend registries, and enforced by ArchUnit, Semgrep, contract CLI checks, and CI scripts. Execution is split into nested lanes so inventory, authoring, runtime wiring, and guardrail verification can run in parallel while a meta-orchestrator owns integration and evidence.

**Tech Stack:** Node contract CLI, JSON Schema 2020-12, JSONC parsing, YAML parsing, TypeScript generated bindings, Java generated DTO/registry classes, Spring Boot backend, JUnit/ArchUnit, Semgrep, pnpm scripts, Maven tests, SHACL/Jena for semantic apply validation.

---

## Non-negotiable definition of done

A contract pack is implemented only when all boxes below are true for that pack:

- [ ] Source contract files exist in `implementations/leumitdb/contracts/<pack>/` or an explicit mirror manifest maps from the canonical spec path.
- [ ] Source contract files validate with the Contract Kernel CLI.
- [ ] Examples/fixtures validate, including invalid fixtures failing with named diagnostics.
- [ ] Generated TypeScript bindings exist when the pack has frontend consumers.
- [ ] Generated Java DTOs/registry entries exist when the pack has backend consumers.
- [ ] Generated output is stale-checkable with `pnpm run contracts:check`.
- [ ] Runtime code imports generated bindings or explicitly named handwritten adapters allowed by the pack manifest.
- [ ] Semgrep prevents forbidden handwritten drift for that pack.
- [ ] ArchUnit prevents backend drift when Java/backend behavior is in scope; if backend behavior is not in scope, the row below must state why ArchUnit is not applicable.
- [ ] CI scripts run the pack-specific contract check.
- [ ] Evidence is recorded in `implementations/leumitdb/docs/reports/contracts/<pack>-implementation-evidence.md`.

## Meta-orchestrator structure for deepest nested execution

```text
Meta-Orchestrator: Contract Kernel Integrator
├── Program A: Contract Kernel Core
│   ├── A1 inventory subagent: source/spec/pack inventory
│   ├── A2 builder subagent: JSONC normalize + schema dialect validator
│   ├── A3 builder subagent: generated TS/Java/doc target writer
│   ├── A4 reviewer subagent: kernel CLI tests + stale-output tests
│   └── A5 guardrail subagent: generic Semgrep/ArchUnit/CI guards
├── Program B: SemanticShell Contract Packs
│   ├── B1 foundation surfaces squad
│   │   ├── command-validation
│   │   ├── state-management
│   │   ├── event-bus
│   │   ├── saved-state
│   │   └── operation-overlay
│   ├── B2 UI/surface squad
│   │   ├── editor-surface
│   │   ├── code-editor-surface
│   │   ├── ui-binding
│   │   ├── graph-surface
│   │   ├── graph-command
│   │   └── graph-runtime
│   ├── B3 integration/provider squad
│   │   ├── workbench-contribution
│   │   ├── client-integration
│   │   ├── editor-provider
│   │   ├── node-selection
│   │   └── handoff-proposal
│   └── B4 shell domain squad
│       ├── theme
│       └── user-management
├── Program C: LeumitDB Contract Packs
│   ├── C1 API/security squad
│   │   ├── users
│   │   ├── ibmi-connection-profiles
│   │   ├── avatica-url-contract
│   │   ├── avatica-user-connection
│   │   └── frontend-api
│   ├── C2 command/runtime squad
│   │   ├── commands
│   │   ├── command-contracts
│   │   ├── validation-issues
│   │   ├── operation-overlays
│   │   └── saved-states
│   ├── C3 shell contribution squad
│   │   ├── state-and-events
│   │   ├── node-classes
│   │   ├── surface-bindings
│   │   ├── ui-bindings
│   │   ├── provider-input-output
│   │   └── handoffs
│   └── C4 semantic/domain squad
│       ├── l0-relationships
│       ├── object-permissions
│       └── function-packs
├── Program D: ApplicationShell/docs/specs Module/Package Contract Surfaces
│   ├── D1 ibmi-calcite-workbench command inventory owner
│   ├── D2 ibmi-calcite-virtual-db package boundary owner
│   ├── D3 frontend-shell static guardrail owner
│   ├── D4 command-runtime semantics owner
│   └── D5 generated-docs owner
└── Program E: Integration and Evidence
    ├── D1 CI script owner
    ├── D2 ArchUnit owner
    ├── D3 Semgrep owner
    ├── D4 runtime adoption owner
    └── D5 evidence dashboard owner
```

## Required files and ownership

### Contract Kernel core files

- [ ] Create `implementations/leumitdb/contracts/kernel/contract-pack.schema.json` — validates pack metadata, source specs, generated targets, guardrail declarations, and N/A reasons.
- [ ] Create `implementations/leumitdb/contracts/kernel/model-contract-dialect.schema.json` — encodes allowed model dialect keywords from [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect]].
- [ ] Create `implementations/leumitdb/contracts/kernel/command-contract.schema.json` — enforces command id, handler key, kind, source targets, changed resources, events, validation targets, semantic validation, and snapshot policy.
- [ ] Create `implementations/leumitdb/contracts/kernel/generated-target.schema.json` — enforces generated-only roots and target ownership.
- [ ] Create `implementations/leumitdb/contracts/kernel/guardrail.schema.json` — requires Semgrep, ArchUnit, and CI guard declarations or explicit N/A explanations.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/validate.mjs` — validates all contract packs, examples, generated targets, guardrail declarations, and normalized output.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/generate.mjs` — generates TS/Java/runtime JSON/docs from normalized packs.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/check-generated.mjs` — compares regenerated TypeScript, Java, runtime JSON, and generated Markdown docs to checked-in files.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/pack-inventory.mjs` — prints source/spec/generated/evidence status for every pack.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/validate-command-inventory.mjs` — validates `ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md` against generated command contracts.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/validate-shacl.mjs` — validates required Turtle shape files exist, parse, and are referenced by semantic apply contracts.
- [ ] Create `implementations/leumitdb/tools/contract-kernel/generate-docs.mjs` — generates stale-checkable Markdown docs for commands, selectors, graph gestures, validation codes, VDB artifacts, and Avatica usage.
- [ ] Modify `implementations/leumitdb/package.json` — replace the current one-file `contracts:check` with full kernel validation and generation check.
- [ ] Modify `implementations/leumitdb/.semgrep.yml` — add pack-specific drift-prevention rules listed in the matrix.
- [ ] Modify `implementations/leumitdb/backend/src/test/java/com/leumitdb/architecture/ArchitectureRulesTest.java` — add backend contract adoption and generated-boundary rules.
- [ ] Create `implementations/leumitdb/docs/reports/contracts/README.md` — evidence index.
- [ ] Create `implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md` — generated or maintained implementation status table.

### Generated roots

- [ ] Use `implementations/leumitdb/frontend/src/generated/contracts/semantic-shell/**` for SemanticShell generated frontend bindings.
- [ ] Use `implementations/leumitdb/frontend/src/generated/contracts/leumitdb/**` for LeumitDB generated frontend bindings.
- [ ] Use `implementations/leumitdb/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/**` for SemanticShell generated Java DTOs/registries.
- [ ] Use `implementations/leumitdb/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/**` for LeumitDB generated Java DTOs/registries.
- [ ] Use `implementations/leumitdb/build/contracts/**` for normalized strict JSON runtime artifacts.
- [ ] Use `implementations/leumitdb/semantic/shapes/**/*.ttl` for source SHACL/Turtle shapes mirrored or authored from canonical specs.
- [ ] Use `implementations/leumitdb/docs/vault/Generated/**/*.md` for generated Markdown docs required by Contract Kernel and module/package specs.

## Common guardrail templates every contract must instantiate

### CI script guardrails

- [ ] `pnpm run contracts:validate` runs `node tools/contract-kernel/validate.mjs`.
- [ ] `pnpm run contracts:generate` runs `node tools/contract-kernel/generate.mjs`.
- [ ] `pnpm run contracts:check` runs validation plus stale generated output check.
- [ ] `pnpm run contracts:inventory` writes or prints every pack status.
- [ ] `pnpm run lint` includes `contracts:check`, Semgrep, shell policy, dependency-cruiser, and backend architecture tests.
- [ ] `mvn -f backend/pom.xml -Dtest=ArchitectureRulesTest test` remains an explicit backend guard.

### Semgrep guardrails

- [ ] `contract.no-handwritten-generated-imports`: forbid editing/importing from generated roots except via generated exports.
- [ ] `contract.no-product-dto-shadow`: forbid frontend/backend local interfaces/classes with names matching generated contract DTOs outside generated roots or declared adapters.
- [ ] `contract.no-direct-fetch-outside-api-adapters`: forbid `fetch('/api/...')` outside generated/approved API adapters.
- [ ] `contract.no-command-id-string-outside-registry`: forbid ad-hoc command id literals outside generated command registry and tests.
- [ ] `contract.no-preview-mutation`: forbid preview handlers calling repository save/update/delete or snapshot writers.
- [ ] `contract.no-undeclared-command-button`: forbid clickable buttons/menu items that lack a generated command id or explicit local UI-only action declaration.
- [ ] `contract.no-unregistered-graph-gesture`: forbid graph gesture handlers that do not produce a generated graph command candidate.
- [ ] `contract.no-editor-save-bypass`: forbid editor save/apply behavior outside generated command bindings.
- [ ] `contract.no-table-value-path-drift`: forbid table/editor value paths not declared in generated/canonical binding manifests.
- [ ] `contract.no-custom-renderer-forbidden-import`: forbid product custom renderer imports outside approved render adapter boundaries.
- [ ] `contract.no-avatica-ddl-authoring-path`: forbid Avatica/Calcite DDL or mutable SQL authoring path for product state.
- [ ] `contract.apply-requires-semantic-plan`: enforce `SemanticApplyCommandHandler` and non-empty `SemanticValidationPlan` for apply commands.
- [ ] `contract.no-secret-response-fields`: forbid `password`, `passwordHash`, `sessionId`, and secret fields in response/view DTO declarations.
- [ ] `contract.pack-evidence-required`: flag pack manifests without evidence file path.

### ArchUnit guardrails

- [ ] `generated_classes_are_not_handwritten`: generated Java packages must contain only generated source marker headers.
- [ ] `controllers_use_generated_or_adapter_dtos`: REST controllers cannot expose anonymous maps or product-local DTOs for contracted endpoints.
- [ ] `command_handlers_match_generated_registry`: backend command handlers must match generated command registry ids and handler keys.
- [ ] `apply_commands_require_semantic_validation`: apply command handlers implement `SemanticApplyCommandHandler` and declare shapes.
- [ ] `preview_commands_are_read_only`: preview handlers cannot depend on repository mutator classes or snapshot writers.
- [ ] `command_results_match_runtime_contract`: command results must use generated statuses/payload fields including validation issues, changed resources, focus/panel/operation/job/modal fields.
- [ ] `operations_and_jobs_are_distinct`: foreground operations and async jobs must use generated lifecycle DTOs and cannot be represented as toast strings.
- [ ] `modal_open_policy_is_command_declared`: backend-driven modal/dialog requests must come from generated command result policy, never ad-hoc response maps.
- [ ] `generic_connection_provider_states`: connection provider state DTOs must use generated contract types or manifest-listed adapters.
- [ ] `secret_fields_never_returned`: classes with `View`, `Response`, or `Result` suffix cannot expose password/hash/session secret fields.
- [ ] `contract_adapters_are_explicit`: handwritten adapters must live under declared adapter packages and be listed in the pack manifest.

## Platform Contract Kernel implementation lane

| Contract | Canonical path | Implements | ArchUnit guard | Semgrep guard | CI/script guard |
|---|---|---|---|---|---|
| platform.contract-kernel | [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec]] | JSONC normalization, strict JSON runtime artifacts, typed registry, generated TS/Java/Markdown docs, SHACL/Turtle shape registration, preview/apply/snapshot/event rules | backend generated registry, handler-key matching, generated Java boundary, command runtime result/status rules | generic contract drift rules plus generated-doc and SHACL reference drift rules | `contracts:validate`, `contracts:generate`, `contracts:check`, `contracts:inventory`, `contracts:docs:check`, `contracts:shacl:check` |

### Task PK-001: Implement kernel inventory and pack manifest validation

- [ ] Create failing tests in `implementations/leumitdb/tools/contract-kernel/tests/validate.test.mjs` for duplicate pack id, missing guardrail declaration, missing source spec, and invalid generated target root.
- [ ] Implement `contracts/kernel/contract-pack.schema.json` with required fields: `id`, `owner`, `sourceSpecs`, `sourceFiles`, `generatedTargets`, `runtimeRegistrations`, `guardrails`, `evidenceFile`.
- [ ] Implement `tools/contract-kernel/validate.mjs` to load all `contracts/**/contract-pack.json` files and produce deterministic diagnostics.
- [ ] Run `node --test tools/contract-kernel/tests/validate.test.mjs`; expected final result: PASS.
- [ ] Commit in `implementations/leumitdb`: `feat(contracts): validate contract pack manifests`.

### Task PK-002: Implement JSONC normalization and model dialect validation

- [ ] Create tests for valid JSONC, invalid JSONC, unknown dialect keyword, `forbiddenProperties`, `requiresWhen`, `uniqueBy`, and `noNameCollisionWithin`.
- [ ] Implement model dialect validator in `tools/contract-kernel/lib/model-dialect.mjs`.
- [ ] Emit normalized strict JSON to `build/contracts/<pack>/<artifact>.json`.
- [ ] Run `pnpm run contracts:validate`; expected final result: PASS for implemented packs and named diagnostics for packs still awaiting migration.
- [ ] Commit: `feat(contracts): normalize and validate model contracts`.

### Task PK-003: Implement generation and stale-output checks

- [ ] Create tests that generated TS changes fail `--check`.
- [ ] Create tests that generated Java changes fail `--check`.
- [ ] Implement `tools/contract-kernel/generate.mjs` for TypeScript DTOs, Java records/enums, and registry JSON.
- [ ] Implement `tools/contract-kernel/check-generated.mjs` to compare generated output byte-for-byte.
- [ ] Replace current `contracts/frontend-api/scripts/generate-frontend-contracts.mjs` usage with the kernel generator.
- [ ] Run `pnpm run contracts:generate && pnpm run contracts:check`; expected final result: PASS.
- [ ] Commit: `feat(contracts): generate contract bindings from packs`.

## Contract implementation and guardrail matrix

Legend:

- **A:** ArchUnit guard required.
- **S:** Semgrep guard required.
- **C:** CI/script guard required.
- **N/A:** not applicable for that guardrail; reason is in the cell.

### SemanticShell contracts

| Contract | Canonical path | Required implementation evidence | ArchUnit guard | Semgrep guard | CI/script guard | Execution owner |
|---|---|---|---|---|---|---|
| command-validation-contract | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | Generated product-neutral command envelope/result/issue TypeScript; backend uses either generated Java targets added by this plan or explicit manifest-listed adapters until Java targets exist; invalid envelope tests. | A: command controller and dispatcher must use generated Java command DTOs once added, or manifest-listed adapters; handlers must return declared result statuses and validation issue targets. | S: no local `CommandRequest`/`CommandResult` DTO shadows; no unknown command id literals; no result success inferred from partial payloads. | C: schema/examples/commands validate, generated output stale-checks, and Java target expansion/adapters are recorded in pack manifest. | B1-command-validation |
| state-management-contract | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | Generated state key/snapshot/patch types; frontend state APIs consume generated types; store tests prove shallow patch replacement and typed API/event ingress. | N/A: no backend Java required unless server state storage is added; if added, adapter class must be manifest-listed. | S: no ad-hoc state key strings outside generated registry; no untyped backend response/event ingress into shell state. | C: state examples validate; generated TS stale-checks; state store tests prove shallow replacement semantics. | B1-state-management |
| event-bus-contract | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | Generated event envelope/event ids; frontend event bus uses generated ids; product event schemas register before contribution startup. | N/A: frontend event bus only in current scope; backend event emission later requires generated Java event registry rule. | S: no ad-hoc event id strings outside generated event registry; product events must be product-prefixed and registered. | C: event schemas/examples validate; event registry generation check; startup validation fails missing product event schema refs. | B1-event-bus |
| saved-state-contract | [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec]] | Generated saved-state payload/action DTOs; backend save/restore commands use generated DTOs; no session/secret persistence. | A: saved-state backend DTOs generated or adapter-listed; save/restore handlers match generated registry. | S: no saved state payload includes session/secret fields; no local DTO shadows. | C: saved-state examples and invalid secret fixture validate. | B1-saved-state |
| operation-overlay-contract | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | Generated progress/log/action/state/event DTOs; operation UI consumes generated types. | A: backend operation response/event DTOs generated or adapter-listed. | S: no password/secret tokens in operation log DTOs or log append calls. | C: operation examples validate; redaction fixtures fail as expected. | B1-operation-overlay |
| editor-surface-contract | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | Generated editor surface binding; frontend editor host consumes generated binding. | N/A: frontend surface binding only. | S: no local editor binding interfaces outside generated/adapters. | C: schema/examples validate and generated TS stale-checks. | B2-editor-surface |
| code-editor-surface-contract | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | Generated code editor binding; CodeMirror/SQL editor surfaces consume it. | N/A: frontend editor surface only unless backend provider DTOs are added. | S: no direct CodeMirror binding model drift outside generated adapters. | C: code-editor examples validate; generated TS check. | B2-code-editor |
| ui-binding-contract | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | Generated UI binding types; shell primitives expose contract slots/selectors; backend-changing bindings reference valid command ids and apply/validation flows. | N/A: frontend primitive contract only; backend effects are enforced through command-validation/command-contract rows. | S: forbid raw product selectors/slots not declared by generated UI binding contract; forbid backend-changing controls without valid command id; forbid bindings outside shell-owned targets. | C: UI binding examples validate; shell-policy check includes binding inventory, command refs, target boundaries, and symbolic state expressions. | B2-ui-binding |
| graph-surface-contract | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | Generated graph instance/session/change/envelope DTOs; graph host consumes generated types; durable graph edits are delegated to graph-command/graph-runtime candidates. | N/A: graph surface projection/session state is frontend-only unless persisted graph session is backend-owned; backend graph mutations are covered by graph-command and graph-runtime rows. | S: no ad-hoc graph node/edge envelope interfaces outside generated/adapters; no graph host durable mutation. | C: graph examples validate and generated TS check; graph host tests prove gestures dispatch candidates rather than mutate. | B2-graph-surface |
| graph-command-contract | [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md]] | Declared graph command ids/sources/target kinds; graph host enriches candidates with graph id and never directly mutates product state. | A: backend graph command handlers must exist only for declared graph command ids/handler keys and must route durable graph effects through command runtime. | S: forbid direct donor/canvas mutation callbacks; forbid graph gestures that bypass command candidate dispatch; forbid undeclared graph command source/target kind strings. | C: graph command contract validation checks command sources, target kinds, disabled reasons, graph id enrichment, and donor callback reconciliation. | B2-graph-command |
| graph-runtime | [[ApplicationShell/SemanticShell/04-contracts/graph-runtime/spec]] | Generated graph command candidate/surface runtime types; add/generated Java `GraphCommandCandidate` target if missing; graph commands are backend commands and must validate before dispatch. | A: backend graph command handlers must match generated graph command registry, accept generated or adapter-listed `GraphCommandCandidate` DTOs, enforce preview/apply semantics, and reject commands without generated handler keys. | S: no raw graph command candidate shape outside generated runtime package; no ad-hoc graph command ids outside generated registry. | C: graph-runtime examples validate; backend graph command contract tests run; codegen manifest must include Java `GraphCommandCandidate` or explicit adapter before adoption. | B2-graph-runtime |
| workbench-contribution-contract | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | Generated contribution manifest; product contributions loaded from generated manifest or manifest-listed adapters; startup reference integrity fails missing/duplicate refs. | N/A: frontend contribution registry unless backend provides contribution manifests; backend-changing actions are enforced through command-validation/apply contracts. | S: forbid direct activity/sidebar/settings registration not present in generated contribution manifest; forbid unmanaged panes and forbidden shell-frame/render-adapter imports. | C: contribution manifests validate; shell-policy checks contribution locations, duplicate/missing refs, shell-frame boundaries, render adapters, and backend-changing command routing. | B3-workbench-contribution |
| client-integration | [[ApplicationShell/SemanticShell/04-contracts/client-integration/spec]] | Generated client command adapter; LeumitDB client adapters use generated adapter types; backend/client command adapters use generated Java DTOs or manifest-listed adapters. | A: backend/client command adapters must use generated Java client-integration DTOs or manifest-listed adapters; backend validation/write bypass is forbidden. | S: forbid client adapter methods not declared by generated adapter contract; forbid direct backend writes from client adapters. | C: client adapter schema/examples validate; generated Java/TS targets or adapter exceptions stale-check. | B3-client-integration |
| editor-provider-contract | [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec]] | Generated completion/diagnostics/hover DTOs; provider endpoints and frontend provider consume generated types. | A: backend provider endpoints use generated request/response Java records if implemented. | S: no local completion/diagnostic/hover DTO shadows. | C: provider examples validate; backend/frontend generated output stale-checks. | B3-editor-provider |
| node-selection-contract | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | Generated node class and selection envelope; explorer/graph/table selection APIs consume generated types. | N/A: selection envelope is frontend state unless backend command envelope accepts it; command-validation ArchUnit covers backend envelope. | S: forbid ad-hoc `nodeKind` strings outside generated node-class registry. | C: valid/invalid selection examples validate. | B3-node-selection |
| handoff-proposal-contract | [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec]] | Generated handoff contract/proposal/envelope; preview/apply/discard flows consume generated types. | A: backend handoff commands use generated DTOs and command registry if implemented. | S: no local proposal DTO shadows; preview handlers cannot mutate. | C: handoff examples validate; command contract check covers preview/apply/discard. | B3-handoff |
| theme-contract | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | Generated theme state/surface context; ThemeProvider/settings consume generated model. | N/A: theme is frontend/local storage in current scope; backend persistence later uses saved-state contract guards. | S: forbid partial ThemeProvider state and raw product theme variable systems. | C: shell-policy theme completeness test and schema/examples validate. | B4-theme |
| user-management-contract | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] | Generated SemanticShell user DTOs/API; host adapter exposes shell-owned user management endpoints; TopBar principal behavior, tab contribution model, password clearing, last-admin/self-delete/duplicate-name rejections, and product-tab isolation are tested. | A: user controllers use generated SemanticShell DTOs or declared host adapters; secret fields forbidden in response classes; admin-only mutators; last-admin and self-delete guards enforced server-side. | S: forbid standalone product user-admin activity; forbid `roles: string[]`, password/hash/session response fields; forbid LeumitDB-owned base user surface; forbid password retention in UI state after submit/cancel. | C: user-management schemas/examples/API validate; backend contract tests for permissions/last-admin/self-delete/duplicate/not-found; shell-policy tests for TopBar principal affordance, tabs, dialog clearing, and product-tab isolation. | B4-user-management |

### LeumitDB contracts

| Contract | Canonical path | Required implementation evidence | ArchUnit guard | Semgrep guard | CI/script guard | Execution owner |
|---|---|---|---|---|---|---|
| users | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | Host adapter/legacy auth DTOs generated or explicitly mapped to SemanticShell user-management; no LeumitDB base user UI. | A: login/current-principal controllers expose generated/adapter DTOs and no password/hash/session response fields. | S: forbid base user-management UI under LeumitDB; forbid secret response fields. | C: users schemas/examples validate; SemanticShell user-management compatibility check. | C1-users |
| ibmi-connection-profiles | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | Generated create/update/connect/profile/runtime DTOs; backend profile commands use generated DTOs; encrypted password only. | A: profile controllers/commands use generated DTOs; profile view cannot expose password; repository is semantic/Jena once backend migration lands. | S: forbid `ibmiPassword` in views/responses/logs; forbid direct REST mutation outside command runtime. | C: schemas/API/commands/examples validate; semantic-shell guard catches relational persistence. | C1-connection-profiles |
| avatica-url-contract | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | Generated Avatica URL parts/parser/formatter DTOs; URL builder tests cover TLS/port/user cases. | A: backend Avatica URL service uses generated URL contract Java types if backend-owned. | S: forbid string-concatenated Avatica URLs outside generated/approved builder. | C: URL examples/rules validate and generated output check. | C1-avatica-url |
| avatica-user-connection | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | Generated user connection DTOs/rules; Avatica auth path maps Basic auth to shell user/profile correctly. | A: Avatica auth components cannot depend on frontend session classes; user lookup returns generated/adapter principal view. | S: forbid frontend session usage in Avatica auth code; forbid password logging. | C: examples validate; backend Avatica auth contract tests. | C1-avatica-user-connection |
| frontend-api | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | OpenAPI 3.1 source, generated frontend API client/types, frontend API adapters consume generated client; backend route conformance is verified against OpenAPI path/operation ids or manifest-listed adapters. | A: backend endpoints must match OpenAPI route/method/operation contracts and use generated Java DTOs only if this plan adds Java target manifests; otherwise explicit adapter conformance tests are required. | S: forbid direct fetch outside generated/approved API adapter; forbid local response DTO shadowing. | C: OpenAPI validates; generated frontend client stale-checks; API adapter import check; backend route conformance check. | C1-frontend-api |
| commands | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | Generated command envelope, command ids, command registry, command DTOs; backend dispatcher uses generated registry. | A: handlers match generated command ids; mutating REST bypass is forbidden; apply commands require semantic plan. | S: no ad-hoc command ids; no command wiring without generated registry entry. | C: command YAML validates; backend command runtime contract tests. | C2-commands |
| command-contracts | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] | Generated preview/apply contract registry with handler keys, changed resources, validation targets, events, snapshot policy. | A: command handlers implement declared handler keys; preview/apply semantics enforced; apply has snapshot policy. | S: preview cannot call mutators; apply cannot omit semantic validation declaration. | C: command-contract examples validate; command inventory completeness check. | C2-command-contracts |
| validation-issues | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | Generated `ValidationIssue` and `ValidationTarget`; all backend validators emit generated shape. | A: backend `ValidationIssue` response types use generated Java or declared adapter. | S: forbid local validation issue shapes outside generated/adapters. | C: validation examples validate; backend validator tests assert target kinds. | C2-validation-issues |
| operation-overlays | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | Generated operation overlay events/log/progress; backend operation progress uses generated DTOs; secrets redacted. | A: operation controllers/events use generated DTOs or adapter; operation log response has no secret fields. | S: forbid password/secret in operation logs and overlay events. | C: valid/invalid operation overlay examples validate. | C2-operation-overlays |
| saved-states | [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | Generated saved-state manifest/state DTOs; save/restore commands use generated model; no session/secret fields. | A: saved-state handlers use generated Java DTOs and command registry. | S: forbid session/secret keys in saved-state schemas and payload construction. | C: saved-state examples validate; generated stale-check. | C2-saved-states |
| state-and-events | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | LeumitDB state keys/events validate as contract data; frontend invalidation uses canonical or generated ids when a target manifest exists. | N/A: this pack currently declares no backend service/controller/repository/migration/generated backend DTO; backend emitters, if introduced, must first add generated Java targets or manifest-listed adapters. | S: forbid ad-hoc LeumitDB event/state key strings outside canonical manifest or generated registry. | C: examples validate; canonical event/query-key drift check; generated stale-check only after target manifest exists. | C3-state-events |
| node-classes | [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]] | Canonical node class manifest validates explorer tree/graph/table selections; generated registry is optional and requires adding a codegen manifest first. | N/A: node-class registry is frontend/contract data and this pack declares no backend DTO/service; command-validation covers backend selection envelopes when commands consume selections. | S: forbid ad-hoc explorer node kind strings outside canonical manifest or generated node registry when generated. | C: node examples validate; shell-policy tree checks use canonical manifest; generated checks only after target manifest exists. | C3-node-classes |
| surface-bindings | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | Canonical surface binding manifest validates node-to-surface variants, secondary selection, command placement; generated bindings are optional and require adding a codegen manifest first. | N/A: frontend contribution binding only; this pack declares no backend service/controller/repository/migration/generated backend DTO. | S: forbid direct surface registration not declared by canonical or generated surface binding; forbid stale secondary selection retention. | C: surface examples validate; shell-policy contribution checks; generated checks only after target manifest exists. | C3-surface-bindings |
| ui-bindings | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | Canonical UI binding manifest validates toolbar/context-menu/secondary/overlay bindings, stable test ids, and command references; generated bindings are optional and require adding a codegen manifest first. | N/A: frontend UI binding only; this pack declares no backend service/controller/repository/migration/generated backend DTO. | S: forbid product controls without canonical/generated command/selector binding; forbid dead buttons without command mapping; forbid settings UI outside OverlayHost/modal flow. | C: UI examples validate; frontend shell-policy dead-control, command-placement, secondary-target, and stable-test-id checks. | C3-ui-bindings |
| provider-input-output | [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]] | Provider request/response DTO contracts validate; generated DTOs require adding a target manifest first, otherwise backend/frontend use manifest-listed adapters. | A: backend provider endpoints must use generated Java DTOs when target manifest exists, or manifest-listed adapters with conformance tests. | S: forbid local provider DTO shadows outside declared adapters. | C: provider examples validate; backend/frontend generated output checks only after target manifest exists; adapter conformance tests otherwise. | C3-provider-io |
| handoffs | [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]] | Handoff/proposal DTO contracts validate; generated DTOs require adding a target manifest first, otherwise proposal flows use manifest-listed adapters. | A: backend handoff commands use generated DTOs when target manifest exists, or manifest-listed adapters; preview/apply/discard cannot mutate before apply. | S: forbid local handoff/proposal DTO drift outside declared adapters. | C: examples validate; generated output check only after target manifest exists; adapter conformance tests otherwise. | C3-handoffs |
| l0-relationships | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | Generated relationship DTOs; Jena/semantic relationship store validates relationships; Calcite metadata projection consumes generated shape. | A: relationship services use generated DTOs/adapter and no relational canonical state. | S: forbid local relationship DTO shadows and relational repository canonical state. | C: relationship examples validate; SHACL/Jena validation test runs. | C4-l0-relationships |
| object-permissions | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | Generated permission/action/visibility DTOs; backend authorization uses generated permission ids. | A: backend permission checks use generated permission enum or manifest-listed adapter. | S: forbid ad-hoc permission strings outside generated permission registry. | C: permission examples validate; authorization tests prove enforcement. | C4-object-permissions |
| function-packs | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | Generated function pack/version/exported function DTOs; code editor/runtime consumes generated function contract. | A: backend function-pack endpoints/commands use generated DTOs if implemented. | S: forbid user-authored function pack shapes outside generated contract; forbid runtime publication bypassing validation. | C: valid/invalid function-pack examples validate; generated output check. | C4-function-packs |

### ApplicationShell/docs/specs module/package contract surfaces

| Contract surface | Canonical path | Required implementation evidence | ArchUnit guard | Semgrep guard | CI/script guard | Execution owner |
|---|---|---|---|---|---|---|
| ibmi-calcite-workbench command inventory | [[ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md]] | Every `commands.ibmi.*` id, source, target, result target, preview/apply/job/operation kind, and changed resource is represented in generated command contracts. | A: backend handlers match inventory ids/kinds/handler keys; no mutating endpoint bypasses command runtime. | S: forbid invented command ids, invented targets, dead controls, and direct graph/editor/table mutation outside inventory commands. | C: `validate-command-inventory.mjs` diff-checks inventory against generated registry and fails missing semantic validation/snapshot/job/operation fields. | D1-command-inventory |
| ibmi-calcite-workbench graph/schema invariants | [[ApplicationShell/modules/ibmi-calcite-workbench/spec]] and [[ApplicationShell/modules/ibmi-calcite-workbench/requirements.md]] | Graph relationship gestures and Calcite view graph edits become backend command candidates; schema membership and relationship invariants have SHACL/Turtle or equivalent validators. | A: graph relationship apply handlers implement semantic validation and changed-resource events; Calcite view dependency edges remain read-only. | S: forbid graph gestures mutating frontend state directly; forbid editable Calcite dependency edges; forbid schema membership edits without semantic validator. | C: graph gesture tests, command inventory tests, and `contracts:shacl:check` cover graph/schema invariants. | D1-workbench-invariants |
| ibmi-calcite-virtual-db package boundary | [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]] | DTO family separation, explicit compiled snapshots, Calcite/Avatica runtime boundary, no runtime state in explorer tree, no Avatica DDL authoring path. | A: package/runtime classes separate authoring DTOs from compiled snapshots; Avatica exposes only active compiled artifacts; no REST/DDL path mutates authoring state. | S: forbid DTO family mixing, runtime state in tree models, Avatica DDL authoring, and direct repository writes from Avatica endpoints. | C: package boundary tests validate save vs compile/activate, Avatica metadata visibility only after activation, and DTO boundary rules. | D2-package-boundary |
| frontend-shell static guardrails | [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec]] | Lint failures for direct fetches, undeclared command buttons, graph mappings, editor save behavior, table value paths, custom renderer forbidden imports, and backend writes outside commands. | N/A: frontend-shell static UI rules are not Java backend rules; backend write bypass is already covered by command-runtime ArchUnit. | S: implement explicit frontend-shell Semgrep rules for all listed failure modes. | C: shell-policy and Semgrep checks run in `pnpm run lint`; generated selector/test-id docs stale-check. | D3-frontend-shell-guards |
| command-runtime semantics | [[ApplicationShell/SemanticShell/06-backend/command-runtime/spec]] | Generated command result statuses/payloads, validation issue targets, operation/job lifecycle, modal policy, connection provider states, operation-vs-job distinction. | A: backend command runtime uses generated status/result/job/operation/modal DTOs; handlers cannot fake jobs/operations as toasts. | S: forbid `operationStarted`/`jobId`/modal result maps outside generated result builders; forbid direct modal opening from product code. | C: command-runtime contract tests cover statuses, payloads, validation issue targets, operations, jobs, modals, and connection states. | D4-command-runtime |
| generated documentation | [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec]], [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec]], [[ApplicationShell/modules/ibmi-calcite-workbench/spec]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]] | Generated Markdown docs for shell regions, selectors, command catalog, graph gestures, test ids, VDB artifacts, Avatica usage, validation codes, and contract diagrams. | N/A: generated docs are build artifacts, not Java architecture. | S: forbid committed generated docs that lack source header or are stale against normalized contracts. | C: `contracts:docs:check` byte-compares generated Markdown docs. | D5-generated-docs |

## Phase 1: Inventory and mirror all canonical contracts

- [ ] Meta-orchestrator creates `implementations/leumitdb/contracts/semantic-shell/<pack>/contract-pack.json` for every SemanticShell row above.
- [ ] Meta-orchestrator creates `implementations/leumitdb/contracts/leumitdb/<pack>/contract-pack.json` for every LeumitDB row above.
- [ ] Each `contract-pack.json` lists `canonicalSpec`, `schemas`, `commands`, `examples`, `tests`, `generatedTargets`, `guardrails`, and `evidenceFile`.
- [ ] Each inventory subagent copies or references canonical schema/command/example files exactly; no contract semantic edits in this phase.
- [ ] D1 inventories `ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md` as a first-class contract source.
- [ ] D2 inventories `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/**` package boundary resources as first-class contract sources.
- [ ] Run `node tools/contract-kernel/pack-inventory.mjs`; expected final result: all packs listed with source file counts matching the canonical inventory.
- [ ] Commit: `chore(contracts): inventory canonical contract packs`.

## Phase 2: Implement contract validation pack-by-pack

For each contract pack in the matrix:

- [ ] Write pack-local validation test in `tools/contract-kernel/tests/<owner>-<pack>.test.mjs`.
- [ ] Test valid examples pass.
- [ ] Test invalid examples fail with named diagnostic codes.
- [ ] Test every schema file parses as JSON Schema 2020-12 or declares its exact supported dialect.
- [ ] Test every command YAML has command id, kind, handler key when required, changed resources when apply, events when emitting, and semantic validation when applying semantic state.
- [ ] Run `node --test tools/contract-kernel/tests/<owner>-<pack>.test.mjs`; expected final result: PASS.
- [ ] Write evidence file `ApplicationShell/docs/reports/contracts/<owner>-<pack>-implementation-evidence.md` with command output.
- [ ] Commit per pack or per tightly coupled squad.

## Phase 3: Generate and adopt frontend bindings

- [ ] Generate SemanticShell frontend bindings under `frontend/src/generated/contracts/semantic-shell/**`.
- [ ] Generate LeumitDB frontend bindings under `frontend/src/generated/contracts/leumitdb/**`.
- [ ] Replace handwritten frontend DTO imports with generated imports pack-by-pack.
- [ ] Add Semgrep rule to reject local DTO shadows after each pack migrates.
- [ ] Run `pnpm --filter @leumitdb/frontend typecheck`; expected final result: PASS after each migrated squad.
- [ ] Run `pnpm run contracts:check`; expected final result: PASS.
- [ ] Run `pnpm run contracts:docs:check`; expected final result: PASS for stale-checkable Markdown docs.
- [ ] Commit per squad.

## Phase 4: Generate and adopt backend bindings

- [ ] Generate SemanticShell Java DTOs/registries under `backend/src/main/generated/java/com/applicationshell/generated/semanticshell/**`.
- [ ] Generate LeumitDB Java DTOs/registries under `backend/src/main/generated/java/com/applicationshell/generated/leumitdb/**`.
- [ ] Modify backend controllers/handlers to use generated records or declared handwritten adapters.
- [ ] Add ArchUnit tests enforcing generated/adapted DTO usage for migrated packs.
- [ ] Run `mvn -f backend/pom.xml -Denforcer.skip=true -Dtest=ArchitectureRulesTest test`; expected final result: all contract-specific architecture rules pass for migrated packs.
- [ ] Commit per backend squad.

## Phase 5: Wire command contracts to runtime semantics

- [ ] Generate command registry from `commands`, `command-contracts`, `graph-command-contract`, `graph-runtime`, and IBM i command inventory sources.
- [ ] Replace hardcoded `CommandContractRegistry.COMMAND_IDS` with generated registry.
- [ ] Require every command handler to declare generated command id and handler key.
- [ ] Validate every `commands.ibmi.*` command id/source/target/result target/kind/changed-resource row from [[ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md]].
- [ ] Implement preview/apply guard: preview rejects mutation dependencies; apply requires snapshot policy and semantic validation plan.
- [ ] Implement command runtime result contract: statuses, payload fields, validation issue targets, focus/panel outputs, modal policy, operation lifecycle, job lifecycle, connection provider states, and operation-vs-job distinction.
- [ ] Implement command runtime check that apply commands create backup snapshot before durable mutation.
- [ ] Separately implement VDB compile/activate snapshot commands: saving/editing does not compile, Avatica sees only explicitly activated compiled snapshots.
- [ ] Implement command runtime check that semantic apply commands run SHACL/Jena validation before commit.
- [ ] Run command runtime tests and ArchUnit tests; expected final result: PASS for migrated command set.
- [ ] Commit: `feat(commands): enforce generated command contracts`.

## Phase 6: Install per-contract guardrails

- [ ] For each row in the matrix, add the Semgrep rule named in the row; this matrix currently declares no Semgrep N/A rows.
- [ ] For each backend-applicable row, add or extend an ArchUnit rule.
- [ ] For each frontend-only row, add a dependency-cruiser, ESLint, shell-policy, or Semgrep guard instead of ArchUnit.
- [ ] Add `tools/contract-kernel/guardrail-audit.mjs` to verify every contract pack has guardrails declared and evidence exists.
- [ ] Run `pnpm run contracts:guardrails`; expected final result: PASS only when every pack has enforceable guardrails or explicit N/A reasons.
- [ ] Commit: `test(contracts): enforce per-pack guardrails`.

## Phase 7: Evidence dashboard and release gate

- [ ] Generate `ApplicationShell/docs/reports/contracts/contract-implementation-dashboard.md` from pack manifests and evidence files.
- [ ] The dashboard has columns: pack, source count, generated TS, generated Java, runtime adoption, Semgrep guard, ArchUnit guard, CI guard, evidence file, status.
- [ ] Add CI gate `pnpm run contracts:release-gate` that fails if any pack status is not `implemented` or explicitly `deferred-with-reason`.
- [ ] Run full verification:
  - [ ] `pnpm run contracts:check`
  - [ ] `pnpm run contracts:guardrails`
  - [ ] `pnpm run contracts:docs:check`
  - [ ] `pnpm run contracts:shacl:check`
  - [ ] `pnpm run contracts:command-inventory:check`
  - [ ] `pnpm run lint`
  - [ ] `mvn -f backend/pom.xml -Denforcer.skip=true -Dtest=ArchitectureRulesTest test`
- [ ] Commit: `docs(contracts): publish implementation evidence dashboard`.

## Global tracking checklist by contract

### Platform

- [ ] platform.contract-kernel — source, validation, generation, runtime registry, guardrails, evidence.

### SemanticShell

- [ ] command-validation-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] state-management-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] event-bus-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] saved-state-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] operation-overlay-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] editor-surface-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] code-editor-surface-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] ui-binding-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] graph-surface-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] graph-command-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] graph-runtime — source, validation, generation, adoption, guardrails, evidence.
- [ ] workbench-contribution-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] client-integration — source, validation, generation, adoption, guardrails, evidence.
- [ ] editor-provider-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] node-selection-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] handoff-proposal-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] theme-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] user-management-contract — source, validation, generation, adoption, guardrails, evidence.

### LeumitDB

- [ ] users — source, validation, generation, adoption, guardrails, evidence.
- [ ] ibmi-connection-profiles — source, validation, generation, adoption, guardrails, evidence.
- [ ] avatica-url-contract — source, validation, generation, adoption, guardrails, evidence.
- [ ] avatica-user-connection — source, validation, generation, adoption, guardrails, evidence.
- [ ] frontend-api — source, validation, generation, adoption, guardrails, evidence.
- [ ] commands — source, validation, generation, adoption, guardrails, evidence.
- [ ] command-contracts — source, validation, generation, adoption, guardrails, evidence.
- [ ] validation-issues — source, validation, generation, adoption, guardrails, evidence.
- [ ] operation-overlays — source, validation, generation, adoption, guardrails, evidence.
- [ ] saved-states — source, validation, generation, adoption, guardrails, evidence.
- [ ] state-and-events — source, validation, generation, adoption, guardrails, evidence.
- [ ] node-classes — source, validation, generation, adoption, guardrails, evidence.
- [ ] surface-bindings — source, validation, generation, adoption, guardrails, evidence.
- [ ] ui-bindings — source, validation, generation, adoption, guardrails, evidence.
- [ ] provider-input-output — source, validation, generation, adoption, guardrails, evidence.
- [ ] handoffs — source, validation, generation, adoption, guardrails, evidence.
- [ ] l0-relationships — source, validation, generation, adoption, guardrails, evidence.
- [ ] object-permissions — source, validation, generation, adoption, guardrails, evidence.
- [ ] function-packs — source, validation, generation, adoption, guardrails, evidence.

### ApplicationShell/docs/specs module/package/runtime surfaces

- [ ] ibmi-calcite-workbench command inventory — source, validation, generation, adoption, guardrails, evidence.
- [ ] ibmi-calcite-workbench graph/schema invariants — source, validation, generation, adoption, guardrails, evidence.
- [ ] ibmi-calcite-virtual-db package boundary — source, validation, generation, adoption, guardrails, evidence.
- [ ] frontend-shell static guardrails — source, validation, generation, adoption, guardrails, evidence.
- [ ] command-runtime semantics — source, validation, generation, adoption, guardrails, evidence.
- [ ] generated documentation — source, validation, generation, adoption, guardrails, evidence.

## Execution command sequence for implementers

```bash
cd /home/anahum/git/appshell/implementations/leumitdb
pnpm run contracts:inventory
pnpm run contracts:validate
pnpm run contracts:generate
pnpm run contracts:check
pnpm run contracts:guardrails
pnpm run contracts:docs:check
pnpm run contracts:shacl:check
pnpm run contracts:command-inventory:check
pnpm run lint
mvn -f backend/pom.xml -Denforcer.skip=true -Dtest=ArchitectureRulesTest test
```

Expected final release state: all commands pass. During migration, failing commands are acceptable only when the failure is already recorded in the evidence dashboard with the owning contract pack and next contractor.

## Self-review coverage

- [x] Platform Contract Kernel included.
- [x] Every SemanticShell contract pack under `ApplicationShell/SemanticShell/04-contracts` included, including `client-integration`, `graph-command-contract`, and `graph-runtime`.
- [x] Every LeumitDB contract pack under `ApplicationShell/LeumitDB/04-contracts` included.
- [x] Every contract row has ArchUnit, Semgrep, and CI/script treatment.
- [x] Every ArchUnit N/A case is justified or replaced; graph-runtime and client-integration are not N/A because graph commands and client command adapters have backend command/runtime implications.
- [x] Plan includes nested agent execution structure.
- [x] Plan includes evidence files so implementation can be known, not guessed.
- [x] Subagent validation pass incorporated: SemanticShell omissions, LeumitDB generated-target corrections, ApplicationShell/docs/specs module/package scope, command-runtime semantics, generated docs, SHACL/Jena, and frontend-shell static guardrails.
