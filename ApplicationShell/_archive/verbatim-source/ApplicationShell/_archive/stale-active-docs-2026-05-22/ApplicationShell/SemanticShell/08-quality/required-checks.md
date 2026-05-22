---
id: semantic-required-checks
status: draft
kind: quality
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Required Checks

- product terms do not appear in SemanticShell files
- every editable node kind has one declared editor surface set and one active variant at a time
- every surface binding references a registered host kind
- every surface command is declared
- every validation target maps to a declared surface target kind
- commands used by UI are declared
- preview does not write saved data
- apply goes through backend validation
- handoff provider cannot write saved data directly
- graph render adapters do not write saved data directly
- shell settings remain in OverlayHost
- settings entry is ActivityBar bottom icon, not an explorer node
- contribution settings sections reference declared UI bindings
- one active handoff rule is documented
- every spec with behavior identifies state bucket
- product events use product-prefixed event names
- event bus is not used as data storage
- shell store does not duplicate server data
- ActivityBar has no badge-count model, cards, or visible text labels beside icons
- Panel tabs require explicit active-activity contribution
- Panel hides when active activity contributes no tabs
- SecondarySideBar content requires explicit active-surface contribution
- direct fetches from generated/custom surfaces are lint failures
- raw Radix/shadcn imports outside shell primitive wrappers are lint failures
- undeclared command buttons are lint failures
- custom render adapters cannot import forbidden modules
- graph gestures require declared command mappings
- table editor columns require value paths
- validation targets resolve to declared surface targets
- OperationDialog uses shell AlertDialog wrapper only
- OperationDialog allowed content is title, description, progress, self-scrolling output, error message, declared actions, and close button
- operation success auto-close requires declared delay
- every SemanticShell note declares required metadata from [[ApplicationShell/spec-system]]
- resource notes use one `sourcePath` only
- resource notes use subfolders when a topic has multiple source files
- resource notes are curated/adapted, not full donor file dumps
- implementation-bearing specs link resource notes instead of upstream paths
- resource notes declare `resourceLevel`, `resourceType`, `curationMode`, and `resourceScope`
- leaf resources have exactly one `sourcePath` and no `sourceResources`
- compilation resources have no `sourcePath` and only local resource-note `sourceResources`
- raw upstream paths appear only in leaf resource `sourcePath`
- all SemanticShell wikilinks resolve
- no resource note contains multiple source sections or oversized donor code blocks
- contract packs satisfy [[ApplicationShell/spec-system#Contract-Pack Standard]]
- contract packs satisfy [[ApplicationShell/spec-system#Contract Methodology Standard]]
- contract packs pass first-pass artifact semantic validation
- planned contract codegen stale check passes once the executable frontend package exists
- forbidden wording scan is clean
- SemanticShell contract examples and quality checker fixtures are not classified as LeumitDB runtime no-mock fixture packs
- product runtime smoke readiness links to [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]] instead of SemanticShell contract examples
- frontend slices satisfy [[ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist]] before implementation-ready claims

## Purpose

Collect required SemanticShell checks that implementation and CI must enforce.

## Repeatable resource-standard command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
```

This command checks required metadata, resource metadata, leaf/compilation source rules, raw upstream path leakage, wikilink resolution, no-dump heuristics, and forbidden wording for SemanticShell.

## Repeatable contract-pack command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
```

This command checks SemanticShell contract pack folders for `spec.md`, required artifacts by `contractKind`, JSON/YAML syntax, empty files, stub text, same-name index links, and forbidden wording.

## Repeatable contract-methodology command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
```

This command checks SemanticShell contract packs for `requirements.md`, `REQ-` and `AC-` lines, `TEST-` lines under `tests/`, and a `spec.md` reference to `requirements.md`.

## Repeatable contract-artifact semantic validation command

Run from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
```

This command checks SemanticShell contract packs for JSON Schema `$ref` targets and supported keyword shape, inferred example/schema validation, OpenAPI `$ref` targets, command artifact references and command ids, and persistence DDL table/column extraction by coarse scan. It uses strict failures only when provable; unmapped examples are reported as non-strict findings.

## Fixture classification

SemanticShell examples and quality fixtures are product-neutral contract/checker fixtures. They validate shell contracts, style boundaries, UI binding boundaries, and artifact semantics. They do not seed LeumitDB runtime state and must not be used as proof that a no-mock backend, IBM i connection, or Avatica query path is ready. Product no-mock runtime readiness is tracked in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

## Planned contract codegen stale-check command

Run from the vault root once `ApplicationShell/frontend` has executable package scripts:

```bash
pnpm --dir ApplicationShell/frontend codegen:check
```

This planned command checks generated SemanticShell contract outputs against the contract-pack artifacts and fails on stale or manually edited generated files.

## Owner

SemanticShell.

## State

No runtime state. The file defines checks.

## Contracts

[[ApplicationShell/spec-system]] and the specs named by each check.

## UI behavior

This spec does not render UI directly.

## Failure behavior

A failed check blocks merge/release for the affected implementation scope.

## Checks

The bullets above are the required checks for this file.


## Style checks

- [[ApplicationShell/SemanticShell/08-quality/style-enforcement]]
- [[ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist]]
- Run `pnpm --dir ApplicationShell/frontend lint:style-boundaries` when frontend source changes.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-268`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.required.checks.open` | Required Checks | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.required.checks.open` | `data-testid="shell.required.checks.open"; aria-label="Open Required Checks"` |
| `shell.required.checks.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.required.checks.refresh` | `data-testid="shell.required.checks.refresh"` |
| `shell.required.checks.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.required.checks.filter.local` | `data-testid="shell.required.checks.search"` |
| `shell.required.checks.list` | Required Checks list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.required.checks.select` | `data-testid="shell.required.checks.list"; role="tree" or role="table"` |
| `shell.required.checks.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.required.checks.apply` | `data-testid="shell.required.checks.primary"` |
| `shell.required.checks.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.required.checks.select` | `data-testid="shell.required.checks.details"` |
| `shell.required.checks.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.required.checks.cancel` | `data-testid="shell.required.checks.cancel"` |
| `shell.required.checks.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.required.checks.submit` | `data-testid="shell.required.checks.submit"` |
| `shell.required.checks.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.required.checks.error"; role="alert"` |
| `shell.required.checks.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.required.checks.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/08-quality/required-checks.md` plus row `IRT-268` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-268`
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
| GF-IRT-268-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
