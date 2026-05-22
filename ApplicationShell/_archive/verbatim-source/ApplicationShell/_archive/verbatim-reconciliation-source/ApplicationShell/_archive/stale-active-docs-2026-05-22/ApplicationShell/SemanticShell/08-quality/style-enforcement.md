---
id: semantic-shell-style-enforcement
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/style-system.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md
testingDeps:
  - ApplicationShell/frontend/scripts/validate-style-boundaries.mjs
---

# Style Enforcement

Style rules are executable.

## Command

```bash
pnpm --dir ApplicationShell/frontend lint:style-boundaries
```

## Rules

- No raw primitive imports outside `src/semantic-shell/ui/**`.
- No product ThemeProvider or theme context.
- No product/global CSS imports outside allowed CSS entry files.
- No direct backend calls in surface/product render code.
- No shell layout/internal store imports in product code.
- No product-owned modal/toast host.
- No repeated hard-coded colors outside theme files.
- Command buttons must declare command id.
- Table columns must declare `valuePath`.
- No product-owned appearance settings or ThemeProvider.
- No command ids encoded into product `data-testid` values.
- No raw Tailwind color drift outside shell semantic color mapping where the checker can prove it.

## Fixture matrix

Valid and invalid fixtures live under:

```text
ApplicationShell/frontend/scripts/fixtures/style-boundaries/
```

The checker must reject every invalid fixture and accept every valid fixture. These are checker fixtures only; they are not no-mock runtime fixture packs and they do not require external services. Product runtime fixture readiness is tracked separately in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

## Failure behavior

A style-boundary violation blocks implementation completion for the touched scope.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-269`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-06 — Validation model and SHACL applicability | satisfied | See `IR-06` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone product route; this is mounted by the host product through `AppShell` contribution registration. |
| ActivityBar item | Host activity selects `shell.platform` only when a contribution declares this slice. |
| ExplorerPane group/node | Explorer group `Platform` owns navigation nodes for `style.enforcement` when the slice is visible. |
| EditorArea surface id | `semanticshell.style.enforcement.surface`. |
| SecondarySideBar behavior | Shows selected-object details when the slice publishes secondary selection; otherwise shows empty guidance. |
| Panel behavior | Shows command result, validation result, or log output routed by the command runtime. |
| OverlayHost/dialog/toast behavior | Blocking commands use `OperationDialog`; non-blocking status uses toast or Panel. |
| Current-user/session prerequisite | Inherited from the host product; SemanticShell does not create product login. |
| Role visibility | Contribution decides visibility; shell hides activities whose contribution predicate is false. |
| Unauthenticated behavior | Inherited from host product before SemanticShell mounts. |
| Forbidden behavior | Shell renders disabled/forbidden contribution state without mounting product internals. |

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

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `style.enforcement.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `style.enforcement.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `style.enforcement.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `style.enforcement.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `style.enforcement.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-269-001: Style Enforcement has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-269-002: Missing items `IR-02, IR-06, IR-07, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-269-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-269-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/08-quality/style-enforcement.md` plus row `IRT-269` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-269`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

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
| GF-IRT-269-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
