---
id: leumitdb-required-checks
status: draft
kind: quality
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Required Checks

- LeumitDB consumes SemanticShell concepts instead of redefining shell
- no LeumitDB custom shell frame exists
- product commands use SemanticShell command runtime
- product surfaces use SemanticShell surface hosts
- handoff flow creates one proposed change group
- manual save/restore is documented
- no concrete auth method is invented
- named metadata sets do not hold copies
- L1 authoring uses the global metadata set
- settings do not appear in explorer trees
- schema namespaces are one-level UI containers only
- every behavior spec identifies state bucket or links to state-management
- product events use `leumitdb.` prefix
- event bus is not used as data storage
- shell store holds ids/layout only, not backend objects
- operation overlays are declared for blocking commands
- operation logs never include passwords
- UI bindings reference declared commands
- LeumitDB does not define a product ThemeProvider
- LeumitDB surfaces use shell UI primitives
- graph render adapters use shell theme CSS variables/style hints
- LeumitDB UI binding checks pass [[ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks|ui-binding-required-checks]]
- raw Radix/shadcn imports outside shell wrappers are lint failures
- direct fetches from generated/custom surfaces are lint failures
- undeclared LeumitDB command buttons are lint failures
- each LeumitDB activity has an activity layout spec
- activity layout specs declare ExplorerPane, EditorArea, SecondarySideBar, Panel, OverlayHost usage
- E2E selectors align with activity layout specs
- LeumitDB activity diagrams reuse SemanticShell Excalidraw primitives
- every LeumitDB note declares required metadata from [[ApplicationShell/spec-system]]
- resource notes use one `sourcePath` only
- resource notes use subfolders when a topic has multiple source files
- resource notes are curated/adapted, not full donor file dumps
- implementation-bearing specs link resource notes instead of upstream paths
- resource notes declare `resourceLevel`, `resourceType`, `curationMode`, and `resourceScope`
- leaf resources have exactly one `sourcePath` and no `sourceResources`
- compilation resources have no `sourcePath` and only local resource-note `sourceResources`
- backend per-spec directories use `spec.md` plus `resources/README.md` when migrated
- raw upstream paths appear only in leaf resource `sourcePath`
- all LeumitDB wikilinks resolve
- no resource note contains multiple source sections or oversized donor code blocks
- contract packs satisfy [[ApplicationShell/spec-system#Contract-Pack Standard]]
- contract packs satisfy [[ApplicationShell/spec-system#Contract Methodology Standard]]
- contract packs pass first-pass artifact semantic validation
- planned contract codegen stale check passes once the executable frontend package exists
- forbidden wording scan is clean
- no-mock fixture readiness matrix is maintained in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]]
- contract examples are not treated as runtime no-mock fixtures
- runtime fixture packs declare external prerequisites and skip policy before Playwright smoke is enabled
- frontend slices satisfy [[ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist]] before implementation-ready claims

## Purpose

Collect required LeumitDB checks that implementation and CI must enforce.

## Repeatable resource-standard command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
```

This command checks required metadata, resource metadata, leaf/compilation source rules, raw upstream path leakage, wikilink resolution, no-dump heuristics, and forbidden wording for LeumitDB.

## Repeatable contract-pack command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB
```

This command checks LeumitDB contract pack folders for `spec.md`, required artifacts by `contractKind`, JSON/YAML syntax, empty files, stub text, same-name index links, and forbidden wording.

## Repeatable contract-methodology command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB
```

This command checks LeumitDB contract packs for `requirements.md`, `REQ-` and `AC-` lines, `TEST-` lines under `tests/`, and a `spec.md` reference to `requirements.md`.

## Repeatable contract-artifact semantic validation command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB
```

This command checks LeumitDB contract packs for JSON Schema `$ref` targets and supported keyword shape, inferred example/schema validation, OpenAPI `$ref` targets, command artifact references and command ids, and persistence DDL table/column extraction by coarse scan. It uses strict failures only when provable; unmapped examples are reported as non-strict findings.

## No-mock fixture readiness

Runtime fixture readiness is tracked in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]]. The matrix separates contract examples, checker fixtures, runtime fixture packs, and smoke path fixtures.

Required policy:

- contract examples under `04-contracts/**/examples/**` validate artifact shape only;
- runtime no-mock packs live under `06-backend/**/resources/fixtures/**`;
- Playwright no-mock smoke must skip only for explicit missing external prerequisites;
- no check may silently fall back from real services to mocks.

## Planned contract codegen stale-check command

Run from the vault root once `ApplicationShell/frontend` has executable package scripts:

```bash
pnpm --dir ApplicationShell/frontend codegen:check
```

This planned command checks generated LeumitDB contract outputs against the contract-pack artifacts and fails on stale or manually edited generated files.

## Owner

LeumitDB.

## State

No runtime state. The file defines checks.

## Contracts

[[ApplicationShell/spec-system]], SemanticShell contracts, and LeumitDB contracts named by each check.

## UI behavior

This spec does not render UI directly.

## Failure behavior

A failed check blocks merge/release for the affected implementation scope.

## Checks

The bullets above are the required checks for this file.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-119`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-01 — Identity and bounded scope | satisfied | See `IR-01` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |
| IR-15 — Evidence chain | satisfied | See `IR-15` subsection below or the explicit packet evidence path. |
| mandatory review | satisfied | Reviewed against IR-SPEC-01 through IR-SPEC-15; unsupported readiness claims are not introduced. |

### IR-SPEC-01 identity and bounded scope

- Frontmatter identity is retained.
- Bounded scope is this note plus the packet task row above.
- In scope: close the listed IR-SPEC gaps for this note.
- Out of scope: product implementation code, broad product readiness claims, and unmanifested edits.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-119-001: Required Checks has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-119-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-119-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-119-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/08-quality/required-checks.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/08-quality/required-checks.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/08-quality/required-checks.md` plus row `IRT-119` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-119`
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
| GF-IRT-119-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
