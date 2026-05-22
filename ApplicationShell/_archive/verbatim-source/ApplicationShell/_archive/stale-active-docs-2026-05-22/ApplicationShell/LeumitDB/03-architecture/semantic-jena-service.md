---
id: leumitdb-semantic-jena-service
status: draft
kind: architecture
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules.md
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md
testingDeps: []
---

# Semantic Jena Service

LeumitDB uses embedded Jena as semantic graph and validation service.

Jena stores graph projections of LeumitDB model state and proposed change groups.

Jena is used for:

- graph-shaped validation;
- SHACL validation;
- relationship checks;
- name and collision checks that are easier as graph checks;
- graph projections for frontend surfaces.

Jena does not serve SQL clients.

Calcite and Avatica serve SQL clients.

## Resources

- [[ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules]]
- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide]]

## Purpose

Define the runtime shape and boundaries for Semantic Jena Service.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-030`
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
| `leumitdb.semantic.jena.service.open` | Semantic Jena Service | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.semantic.jena.service.open` | `data-testid="leumitdb.semantic.jena.service.open"; aria-label="Open Semantic Jena Service"` |
| `leumitdb.semantic.jena.service.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.semantic.jena.service.refresh` | `data-testid="leumitdb.semantic.jena.service.refresh"` |
| `leumitdb.semantic.jena.service.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.semantic.jena.service.filter.local` | `data-testid="leumitdb.semantic.jena.service.search"` |
| `leumitdb.semantic.jena.service.list` | Semantic Jena Service list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.semantic.jena.service.select` | `data-testid="leumitdb.semantic.jena.service.list"; role="tree" or role="table"` |
| `leumitdb.semantic.jena.service.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.semantic.jena.service.apply` | `data-testid="leumitdb.semantic.jena.service.primary"` |
| `leumitdb.semantic.jena.service.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.semantic.jena.service.select` | `data-testid="leumitdb.semantic.jena.service.details"` |
| `leumitdb.semantic.jena.service.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.semantic.jena.service.cancel` | `data-testid="leumitdb.semantic.jena.service.cancel"` |
| `leumitdb.semantic.jena.service.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.semantic.jena.service.submit` | `data-testid="leumitdb.semantic.jena.service.submit"` |
| `leumitdb.semantic.jena.service.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.semantic.jena.service.error"; role="alert"` |
| `leumitdb.semantic.jena.service.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.semantic.jena.service.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.semantic.jena.service.open` | ActivityBar/Explorer/menu selection | `SemanticJenaServiceContribution.open` | `local shell selection` | `none` | `SemanticJenaServiceViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.semantic.jena.service.refresh` | Refresh button or initial load | `SemanticJenaServiceApi.refresh` | `GET /api/leumitdb/semantic-jena-service` | `query params from filter state` | `SemanticJenaServiceView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.semantic.jena.service.validate` | Field blur, form submit, or explicit validate command | `SemanticJenaServiceApi.validate` | `POST /api/leumitdb/semantic-jena-service/validate or backend validation service` | `SemanticJenaServiceRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.semantic.jena.service.apply` | Primary action / Apply / Save / Compile | `SemanticJenaServiceApi.apply` | `POST /api/leumitdb/semantic-jena-service` | `SemanticJenaServiceRequest` | `SemanticJenaServiceResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.semantic.jena.service.cancel` | Cancel button or Escape | `SemanticJenaServiceDialog.cancel` | `local UI-only` | `none` | `SemanticJenaServiceViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-030-001: Semantic Jena Service has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-030-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-030-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-030-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/semantic-jena-service.md` plus row `IRT-030` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-030`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-030-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
