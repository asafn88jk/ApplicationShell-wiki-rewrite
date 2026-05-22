---
id: command-validation-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Command Validation Contract

This entry note points to the cold-ready-ish contract pack for product-neutral command boundary validation.

Pack: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec|Command Validation Contract Pack]]

## Core model

- Command kinds are `preview` and `apply`.
- Command requests carry `commandId`, optional selections, optional command payload, and `source`.
- Command results return `previewed`, `applied`, or `rejected`, with optional validation issues, changed ids, focus/panel/toast routing, or operation overlay request.
- Validation issues use `info`, `warning`, or `error` severity with a stable `code` and message.

## Pack artifacts

- Schemas: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-request.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-result.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/validation-issue.schema.json]]
- Command catalog: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/commands/command-kinds.yaml]]
- Examples: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-request.json]], [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-request.json]], [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-result.json]], [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-result.json]]
- Tests: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/contract-tests|contract-tests]]
- Codegen targets: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files|target-files]]
- Open gaps: [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/open-gaps|open-gaps]]

## Related contracts

Operation overlay requests are defined by [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-211`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.command.validation.contract.open` | ActivityBar/Explorer/menu selection | `CommandValidationContractContribution.open` | `local shell selection` | `none` | `CommandValidationContractViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.command.validation.contract.refresh` | Refresh button or initial load | `CommandValidationContractApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `CommandValidationContractView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.command.validation.contract.validate` | Field blur, form submit, or explicit validate command | `CommandValidationContractApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `CommandValidationContractCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.command.validation.contract.apply` | Primary action / Apply / Save / Compile | `CommandValidationContractApi.apply` | `POST SemanticShell command runtime service` | `CommandValidationContractCommandInput` | `CommandValidationContractCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.command.validation.contract.cancel` | Cancel button or Escape | `CommandValidationContractDialog.cancel` | `local UI-only` | `none` | `CommandValidationContractViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-211-001: Command Validation Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-211-002: Missing items `IR-04, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-211-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-211-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md` plus row `IRT-211` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-211`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/command-validation-contract` | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/requirements]] | requirements input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-request.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-result.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/validation-issue.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/commands/command-kinds.yaml]] | command catalog input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/contract-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/traceability-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-211-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-211-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-211-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-211-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-211-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/validation-issue.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
