---
id: semantic-shell-frontend-ui-spec-completeness-checklist
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md
  - ApplicationShell/SemanticShell/05-frontend/test-selectors.md
  - ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md
  - ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md
testingDeps: []
---

# Frontend UI Spec Completeness Checklist

Use this checklist before any frontend slice is called implementation-ready.

## Required UI Detail

- [ ] The slice links to [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|Workbench Visual Contract]].
- [ ] Layout uses fixed chrome plus bounded split panes, not pixel-only or percent-only sizing.
- [ ] Every visible behavior-bearing control has region, shell primitive, label, icon, tooltip, command/event id, states, state owner, selector, and acceptance check.
- [ ] Every command button uses `data-testid="shell.command.button"` and `data-command-id`.
- [ ] Every icon-only control has tooltip and aria label.
- [ ] Every disabled control has a visible or inspectable disabled reason.
- [ ] Every loading, empty, validation error, backend error, and unsupported state is specified.
- [ ] Every scroll container has an owner.
- [ ] Every behavior-bearing table column declares the value path or value source.
- [ ] Every visual state has shell variable or variant usage; no product-local theme values are introduced.

## Theme and Density

- [ ] The slice uses shell appearance settings only.
- [ ] ThemeProvider remains shell-owned.
- [ ] Tailwind color usage maps through shell semantic color keys.
- [ ] Compact and regular density sizes are specified or inherited.
- [ ] Typography is inherited from shell type roles.
- [ ] Product status colors map to shell variants or graph style hints.

## Visual Acceptance

- [ ] 1440px and 1920px screenshot expectations are documented.
- [ ] Compact and regular density expectations are documented.
- [ ] Light, dark, accent, and high-contrast-border expectations are documented when visual claims are made.
- [ ] No overlapping controls are allowed.
- [ ] No dead empty panels are allowed.
- [ ] No debug labels are visible in production UI.
- [ ] Table content truncates with tooltip instead of breaking layout.
- [ ] SecondarySideBar close/reopen behavior is specified when the sidebar is used.
- [ ] Panel collapse/expand behavior is specified when panel tabs are used.

## Forbidden Ready Claims

A slice is not frontend implementation-ready if it still contains:

- [ ] generic "render a graph" or "render a table" instructions without host, controls, state, and selectors;
- [ ] `TBD`, `TODO`, `later`, `choose appropriate`, or equivalent future-discovery wording in ready instructions;
- [ ] command IDs encoded into product `data-testid` values;
- [ ] raw product colors, product ThemeProvider, product global CSS imports, or raw primitive imports outside shell wrappers;
- [ ] pixel-only shell sizing without responsive bounded behavior;
- [ ] screenshot claims without concrete pass/fail criteria.

## Review Grep

Run from the vault root when frontend specs are touched:

```bash
rg -n "appropriate icon|appropriate control|TBD|TODO|later|render a graph|render a table|pixel-perfect|use a card|nice UI" ApplicationShell/SemanticShell/05-frontend ApplicationShell/LeumitDB/05-frontend
```

Expected result: no hits in ready implementation instructions. Hits in checklist examples or explicit non-ready guidance must be reviewed manually.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-267`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone product route; this is mounted by the host product through `AppShell` contribution registration. |
| ActivityBar item | Host activity selects `shell.platform` only when a contribution declares this slice. |
| ExplorerPane group/node | Explorer group `Platform` owns navigation nodes for `frontend.ui.spec.completeness.checklist` when the slice is visible. |
| EditorArea surface id | `semanticshell.frontend.ui.spec.completeness.checklist.surface`. |
| SecondarySideBar behavior | Shows selected-object details when the slice publishes secondary selection; otherwise shows empty guidance. |
| Panel behavior | Shows command result, validation result, or log output routed by the command runtime. |
| OverlayHost/dialog/toast behavior | Blocking commands use `OperationDialog`; non-blocking status uses toast or Panel. |
| Current-user/session prerequisite | Inherited from the host product; SemanticShell does not create product login. |
| Role visibility | Contribution decides visibility; shell hides activities whose contribution predicate is false. |
| Unauthenticated behavior | Inherited from host product before SemanticShell mounts. |
| Forbidden behavior | Shell renders disabled/forbidden contribution state without mounting product internals. |

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `frontend.ui.spec.completeness.checklist.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `frontend.ui.spec.completeness.checklist.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `frontend.ui.spec.completeness.checklist.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `frontend.ui.spec.completeness.checklist.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `frontend.ui.spec.completeness.checklist.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-267-001: Frontend UI Spec Completeness Checklist has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-267-002: Missing items `IR-02, IR-07, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-267-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-267-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md` plus row `IRT-267` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-267`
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
| GF-IRT-267-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
