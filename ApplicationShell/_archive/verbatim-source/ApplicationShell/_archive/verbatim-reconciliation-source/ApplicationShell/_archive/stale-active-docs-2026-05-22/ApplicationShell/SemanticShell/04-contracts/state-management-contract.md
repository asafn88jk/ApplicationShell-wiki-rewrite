---
id: state-management-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/state-management.md
testingDeps:
  - shell store implemented
---

# State Management Contract

This entry note points to the cold-ready-ish contract pack for product-neutral SemanticShell state models.

Pack: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec|State Management Contract Pack]]

## Core model

Shell state tracks active activity, primary/secondary selections, layout, Panel, and overlay stack. Server state cache keys are contribution-owned but must include enough context to avoid collisions.

Rules:

- Shell store may reference ids from server data, but does not copy server objects.
- Surface models are loaded through server state cache or contribution loaders.
- Mutations invalidate or patch server state cache after command result.
- Primary selection changes clear secondary selection.

## Pack artifacts

- Schemas: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/state-snapshot.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/state-patch.schema.json]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/server-state-key.schema.json]]
- Examples: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/valid-state-snapshot.json]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/invalid-state-snapshot.json]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/valid-state-patch.json]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/invalid-state-patch.json]]
- Tests: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/tests/contract-tests|contract-tests]]
- Codegen targets: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files|target-files]]
- Open gaps: [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/open-gaps|open-gaps]]

## Related contracts

- [[ApplicationShell/SemanticShell/03-architecture/state-management]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-227`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-06 — Validation model and SHACL applicability | satisfied | See `IR-06` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.state.management.contract.open` | ActivityBar/Explorer/menu selection | `StateManagementContractContribution.open` | `local shell selection` | `none` | `StateManagementContractViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.state.management.contract.refresh` | Refresh button or initial load | `StateManagementContractApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `StateManagementContractView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.state.management.contract.validate` | Field blur, form submit, or explicit validate command | `StateManagementContractApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `StateManagementContractCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.state.management.contract.apply` | Primary action / Apply / Save / Compile | `StateManagementContractApi.apply` | `POST SemanticShell command runtime service` | `StateManagementContractCommandInput` | `StateManagementContractCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.state.management.contract.cancel` | Cancel button or Escape | `StateManagementContractDialog.cancel` | `local UI-only` | `none` | `StateManagementContractViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-06 validation model and SHACL applicability

| Validation layer | Applicability and evidence requirement |
|---|---|
| Client-side validation | applies for forms and filters; required fields and local consistency checks block submit. |
| Backend DTO/schema validation | applies for every REST/command payload before service execution. |
| Product-rule validation | applies for permissions, ownership, lifecycle, and state-transition rules. |
| Security/permission validation | applies for session identity and admin/owner visibility rules. |
| Persistence/database constraints | applies when saved records are created, updated, or deleted. |
| SHACL/Jena validation | N/A: no SHACL because this slice is not semantic graph or VDB validation. |
| Contract-pack validation | applies when this note consumes JSON schema, OpenAPI, command YAML, target-file declarations, or examples. |
| Generated-client validation | applies when generated DTO/API clients are used; otherwise N/A with handwritten adapter review. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-227-001: State Management Contract has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-227-002: Missing items `IR-04, IR-06, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-227-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-227-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/state-management-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/state-management-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/state-management-contract.md` plus row `IRT-227` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-227`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/state-management-contract` | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/requirements]] | requirements input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/server-state-key.schema.json]] | schema input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/state-patch.schema.json]] | schema input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/schemas/state-snapshot.schema.json]] | schema input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/invalid-state-patch.json]] | fixture/example input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/invalid-state-snapshot.json]] | fixture/example input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/valid-state-patch.json]] | fixture/example input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/examples/valid-state-snapshot.json]] | fixture/example input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/tests/contract-tests]] | contract test input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/tests/traceability-tests]] | contract test input for `SemanticShell/state-management-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-227-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-227-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/server-state-key.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-227-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/shell-state.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-227-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/state-management-contract/state-patch.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
