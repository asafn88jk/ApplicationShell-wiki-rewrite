---
id: semantic-shell-code-editor-surface-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/README.md
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
testingDeps: []
---

# Code Editor Surface Contract

SemanticShell owns the reusable CodeMirror 6 code editor surface.

Contributions declare language/provider ids and implement product-specific providers.

The cold implementation pack is [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]].

## Contribution platform refinement — 2026-05-20

The code editor surface is contribution-based. SemanticShell owns the reusable CodeMirror host and no-op-safe registries. Optional modules provide SQL, Calcite, Java, Gauge, normalized HTML, DSL/Lezer, repo-source, and collaboration capabilities. Client backend packs provide version-aware completion, diagnostics, hover, compilation, SQL catalog, and Calcite Java-function catalog providers.

Calcite custom functions discovered from authored Java functions on a backend classpath are represented as provider descriptors from the optional Calcite/backend pack boundary. They are not hard-coded in SemanticShell core.

## Rules

- Shell owns CodeMirror host lifecycle.
- Shell owns dirty/read-only state, command dispatch, code-range secondary selection, and issue rendering.
- Contributions provide language registrations, completion providers, issue providers, and save/compile commands.
- SQL and Java are languages using the same shell host.
- Product validation/compile issues become code-range markers plus editor-top blocking issue banner when blocking.

## Pack links

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-209`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-08 — Exact implementation file manifest | satisfied | See `IR-08` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.code.editor.surface.contract.open` | ActivityBar/Explorer/menu selection | `CodeEditorSurfaceContractContribution.open` | `local shell selection` | `none` | `CodeEditorSurfaceContractViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.code.editor.surface.contract.refresh` | Refresh button or initial load | `CodeEditorSurfaceContractApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `CodeEditorSurfaceContractView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.code.editor.surface.contract.validate` | Field blur, form submit, or explicit validate command | `CodeEditorSurfaceContractApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `CodeEditorSurfaceContractCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.code.editor.surface.contract.apply` | Primary action / Apply / Save / Compile | `CodeEditorSurfaceContractApi.apply` | `POST SemanticShell command runtime service` | `CodeEditorSurfaceContractCommandInput` | `CodeEditorSurfaceContractCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.code.editor.surface.contract.cancel` | Cancel button or Escape | `CodeEditorSurfaceContractDialog.cancel` | `local UI-only` | `none` | `CodeEditorSurfaceContractViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-08 exact implementation file manifest

| FM ID | Path | Action | Owner | Purpose | Coupled files/tests | Verification |
|---|---|---|---|---|---|---|
| `FM-IRT-209-SPEC` | `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` | modify | ApplicationShell | Persist this remediation section and remove unsupported readiness ambiguity. | [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]] progress, verification, code review, telemetry | `git diff --check -- ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` |
| `FM-IRT-209-PACKET` | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` | modify | ApplicationShell | Record row completion evidence. | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md`, `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` | `grep -n "IRT-209" ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` |

Product implementation files are not authorized by this spec-remediation packet. A successor product implementation packet must list exact implementation-repo source, test, generated, and migration files before code changes begin.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-209-001: Code Editor Surface Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-209-002: Missing items `IR-04, IR-08, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-209-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-209-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` plus row `IRT-209` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-209`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/code-editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements]] | requirements input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]] | schema input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/executable-checks]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-209-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-209-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
