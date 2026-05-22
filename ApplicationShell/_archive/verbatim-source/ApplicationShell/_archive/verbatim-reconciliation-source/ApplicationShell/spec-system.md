---
id: spec-system
status: draft
kind: index
owner: ApplicationShell
implementationDeps: []
testingDeps: []
---

# Spec System

## Executable truth rule — 2026-05-22

`ApplicationShell` is a specification/source-material tree. It is not an executable implementation root.

The only current executable implementation truth is `[[implementations/leumitdb]]`. Active completion claims must be supported by implementation-repo guardrails, especially:

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run contracts:release-gate
```

Removed roots must not be cited as current implementation evidence:

- `ApplicationShell/backend/**`
- `ApplicationShell/frontend/**`
- `ApplicationShell/codegen/**`
- `ApplicationShell/tools/codegen/**`

ApplicationShell contract packs describe source intent. They are not DONE until the corresponding implementation-repo pack is DONE in `[[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]]` and the release gate accepts it.


## Ordering Rule

User flow → system flow → state model → contract → examples → tests → implementation.

No DTO, contract, persistence model, provider model, or security model appears before the flow and state model that require it.

## Sufficient Spec Standard

A spec is sufficient when a reader can implement or test it without guessing where the behavior lives.

Each behavior spec should answer:

| Question | Required answer |
|---|---|
| What is it? | short purpose and scope |
| Who owns it? | shell, contribution, backend, adapter, or component |
| Where does state live? | component state, shell store, query cache, backend saved data, or operation state |
| What starts it? | user action, command, surface event, backend response, or lifecycle event |
| What contract crosses the boundary? | request/result/event model or surface binding |
| What UI renders it? | shell component, editor surface, Inspector, Panel, OverlayHost, toast |
| What can fail? | validation, backend error, unavailable data, disabled command |
| How is it tested? | contract check, component check, E2E assertion, or backend check |

Minimum sections for new specs:

```text
# Name
Purpose
Owner
State
Contracts
UI behavior
Failure behavior
Checks
```

Tiny glossary/product notes may be shorter, but they must link to the concrete spec that carries the missing details.

## Readiness Standard

Readiness describes how safely a note, contract pack, implementation root, or execution packet can be used for implementation. It is separate from `status:`.

**Implementation-ready has a strict meaning.** It means a cold human or agent worker can implement the slice offline from local vault/repo material without guessing architecture, files, dependencies, UI controls, state ownership, domain behavior, library usage, examples, fixtures, commands, or acceptance checks.

Implementation-ready does **not** mean:

- a scaffold exists;
- a toy mock renders;
- a contract pack validates in isolation;
- links point to donor repos or external docs;
- target folders or `.gitkeep` files exist;
- a plan names a library without copied, curated usage details;
- tests are described but not runnable from a clean checkout.

Use this optional metadata when a note is touched for readiness work:

```yaml
readiness: draft | structured | contracted | packet-ready | cold-ready | implemented
```

Missing `readiness:` is treated as `draft` by reports. Do not rename or rewrite every current note only to add this field.

### Implementation-ready gate

`implementation-ready` is the project standard for a slice, not a separate metadata value. A slice may be called implementation-ready only when all of these are true:

- the executable packet has `packetState: ready` and `readiness: packet-ready`;
- every consumed spec, contract, resource, fixture, package/runtime dependency, and external environment rule is local, current, and linked;
- no P0 gap remains in the slice;
- no section depends on raw upstream links, unstated donor repo inspection, or future discovery;
- the packet includes a full implementation file manifest, dependency analysis, UI/control specification, state-management specification, curated code examples/templates, concrete domain background, fixtures, commands, and acceptance checks;
- all package/runtime dependencies are declared with versions or version policy, installation commands, import paths, and the first files that consume them;
- the ready gate can be verified offline from the repo/vault except for explicitly declared external environments such as an IBM i host, and those environments have deterministic unavailable-environment behavior.

If any item is missing, the slice is **not implementation-ready**. It may be `structured`, `contracted`, `scaffolded`, or `blocked`, but it must not be called implementation-ready.


### Mandatory implementation-ready spec checklist

This checklist is a binding repo standard. Any spec, packet, contract pack, or status report that declares a slice `implementation-ready` must satisfy every applicable item below. Silent omission is failure: if an item does not apply, the spec must state `N/A` with the reason.

#### IR-SPEC-01 Identity and bounded scope

- [ ] Stable `id`, `owner`, `kind`, `status`, `implementationDeps`, and `testingDeps` frontmatter exist.
- [ ] The spec names the bounded feature/slice and the product area it belongs to.
- [ ] In-scope and out-of-scope behavior are explicit.
- [ ] Current readiness label is explicit or inferable as `draft`; no prose implies higher readiness than metadata/evidence supports.
- [ ] Known blockers and unblock conditions are listed.
- [ ] The spec names its direct consumers and upstream dependencies.

Hard fail: required sections contain `TBD`, `later`, `as appropriate`, `etc.`, ellipses, unbounded discovery language, or claims that a broad product area is implementation-ready as one undifferentiated slice.

#### IR-SPEC-02 Product accessibility and shell placement

For any UI/product feature, the spec must state exactly where the feature is reachable:

- [ ] route/path or route absence;
- [ ] ActivityBar item;
- [ ] ExplorerPane group/node;
- [ ] EditorArea surface id;
- [ ] SecondarySideBar behavior;
- [ ] Panel behavior;
- [ ] OverlayHost/dialog/toast behavior;
- [ ] current-user/session prerequisite;
- [ ] role/permission visibility;
- [ ] unauthenticated behavior;
- [ ] unauthorized behavior.

A frontend spec is not implementation-ready if it names a screen without saying how a user reaches it and which shell regions render it.

#### IR-SPEC-03 Concrete UI control manifest

Every visible behavior-bearing control must be listed in a table with these columns:

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|

The manifest must include buttons, inputs, menus, dialogs, tables, filters, toolbar items, empty/loading/error/forbidden states, keyboard/focus behavior, and test selectors. “Render a screen/component/editor” is not a UI spec.

#### IR-SPEC-03B Complete UI component specification

This is a binding repo standard for every active frontend note under `ApplicationShell/SemanticShell/05-frontend/` or `ApplicationShell/LeumitDB/05-frontend/`, except resource notes under `resources/` and archived notes under `_archive/`.

Every such note must contain a section named exactly:

```md
## Complete UI component specification — 2026-05-20
```

The section must either declare a rendered component/surface/layout and satisfy every applicable item below, or declare `Component applicability: support spec / not a rendered component` with an explicit reason and links to the consuming rendered component specs. Silent omission is failure.

For a rendered component, the section must include:

- **Component identity:** component name, component type (`page`, `layout`, `panel`, `toolbar`, `tree`, `table`, `form`, `dialog`, `menu`, `editor`, `graph`, `primitive`, or `support spec`), Atomic Design level (`atom`, `molecule`, `organism`, `template`, `page`, or `system`), owner, status, and consumed contracts/specs.
- **Reachability and shell placement:** exact route or route absence, ActivityBar entry, ExplorerPane group/node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost/dialog/toast behavior, session prerequisite, role/permission visibility, unauthenticated behavior, and unauthorized behavior.
- **Wireframe:** a concrete ASCII/markdown wireframe for every visible component, including region labels, primary controls, scroll containers, resize behavior, selected/empty/loading/error/forbidden states, and compact/narrow behavior when applicable.
- **Visual anatomy:** named slots/regions, labels, icons, control grouping, tab/toolbar/menu placement, and where validation/progress/status appears.
- **Controls manifest:** every behavior-bearing button, input, select, tab, toolbar item, menu item, context-menu item, dialog action, graph/editor gesture, keyboard shortcut, empty/loading/error/forbidden display, and command-palette command in a table with at least: `Control ID`, `Label`, `Type`, `Icon`, `Location`, `Behavior`, `Enabled when`, `Disabled reason`, `Command or API`, `Keyboard`, `ARIA/test selector`.
- **Tables, trees, and lists manifest:** for every table/list/tree, a table with concrete columns or node types, labels/icons, source fields, formatter, sort/filter behavior, width/density where applicable, empty value, selection behavior, row/item action, and context menu. If not applicable, state `N/A` with reason.
- **Dialogs, menus, and popovers manifest:** every overlay/menu/popover with trigger, title/label, fields/actions, destructive confirmation copy, default focus, close behavior, and backend/command mapping. If not applicable, state `N/A` with reason.
- **State ownership:** local component state, shell store state, server state cache, backend-saved state, operation/progress state, generated DTO state, and third-party runtime state such as CodeMirror `EditorState`/`EditorView` or React Flow viewport/node/edge state.
- **Command/API map:** every user or lifecycle action mapped to a command/API, frontend handler, backend endpoint/service or local UI-only handler, request DTO, response DTO, success behavior, and failure behavior.
- **Validation and security:** client validation, backend validation, product-rule validation, permission checks, CSRF/session behavior when relevant, error-code mapping, SHACL/Jena applicability with shape/report mapping or explicit `N/A`, and no-secret logging behavior.
- **Accessibility:** role/ARIA, keyboard navigation, focus order, focus restore, screen-reader labels, contrast/token requirements, reduced motion behavior, and disabled-state explanation.
- **Design tokens and styling:** spacing, typography, color tokens, border/radius/elevation, icon size, density, selected/hover/focus/error states, responsive behavior, and the shell primitive/token source.
- **Generated files and dependency links:** link to the per-spec `Required generated files manifest` or explicitly state that no generated target is consumed; list direct UI/state/contract dependencies and their change impact.
- **Acceptance criteria:** checkbox list proving reachability, controls, table/tree/list columns, overlays, states, commands/APIs, validation, accessibility, generated-file dependency, and visual layout.
- **Verification steps:** exact manual/component/unit/contract checks required for this component. Playwright/E2E may be marked out of scope only if the current packet explicitly excludes it.

Generic generated manifests that say “Refresh/Search/Primary action” are not sufficient unless those controls are the real controls for that component. A note that references a component without this section is `blocked-ui-spec-incomplete`, not implementation-ready.

#### IR-SPEC-04 Command/API contract map

Every user or lifecycle action must map to a real command or API:

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|

The spec must state auth/session requirements, CSRF behavior where relevant, permission checks, error-code mapping, retry/refresh behavior, and whether the command is REST, SemanticShell command runtime, Avatica, backend service-only, or local UI-only.

#### IR-SPEC-05 Backend behavior manifest

Backend-owned or backend-consuming specs must list:

- [ ] package/class manifest;
- [ ] controller endpoints;
- [ ] service methods;
- [ ] repository methods;
- [ ] transaction boundaries;
- [ ] persistence schema/migrations;
- [ ] validation rules;
- [ ] security rules;
- [ ] error mapping;
- [ ] logging/no-secret rules;
- [ ] test fixtures and unavailable-environment behavior.

#### IR-SPEC-06 Validation model and SHACL applicability

Every implementation-ready spec must declare which validation layers apply:

- [ ] client-side validation;
- [ ] backend DTO/schema validation;
- [ ] product-rule validation;
- [ ] security/permission validation;
- [ ] persistence/database constraints;
- [ ] SHACL/Jena validation;
- [ ] contract-pack validation;
- [ ] generated-client validation if applicable.

SHACL must be explicitly marked `applies` with shape/report mapping or `N/A` with reason. User/session CRUD normally uses OpenAPI/DTO/product-rule/security/database validation, not SHACL. Metadata, relationship, field, proposal, and VDB validate/compile flows normally require SHACL mapping when semantic graph validation is claimed.

#### IR-SPEC-07 State ownership map

Every state item must be classified in a table:

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|

Allowed owners include component state, shell store, server state cache, backend saved data, operation/progress state, generated DTO state, and third-party runtime state such as CodeMirror `EditorView` or React Flow viewport/node/edge state.

#### IR-SPEC-08 Exact implementation file manifest

The spec or its executable packet must include exact file rows:

| FM ID | Path | Action | Owner | Purpose | Coupled files/tests | Verification |
|---|---|---|---|---|---|---|

Rules:

- exact files only for executable packets;
- generated files identify generator command and edit policy;
- forbidden files are listed when relevant;
- expected deletes/renames/moves are explicit;
- public exports/import paths are named;
- changed files outside the manifest invalidate the review unless a manifest amendment is recorded before implementation review.

#### IR-SPEC-08A Required generated files manifest

Every implementation-ready spec must contain a `Required generated files manifest` section. The section must either list exact generated target paths or explicitly state `N/A` with reason. Silent omission is failure. Required columns:

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|

Rules:

- generated target paths must remain under the implementation-owned generated roots under [[implementations/leumitdb/frontend/src/generated/contracts]] and [[implementations/leumitdb/backend/src/main/generated]];
- source manifests must link to pack-local `codegen/target-files.md` or `codegen/targets.yaml` when one exists;
- specs without generated files must say `N/A` and name the condition that would require a future manifest;
- current codegen is a safety checker unless the generator implementation writes committed artifacts; target declarations alone are not implementation evidence;
- generated files are never hand edited; implementation packets must list generated files and handwritten consumers separately.

Validator:

```bash
cd implementations/leumitdb && pnpm run contracts:check-generated
```

#### IR-SPEC-09 Dependency impact analysis

The spec or packet must include:

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Verification |
|---|---|---|---|---|---|

This covers npm packages, Maven coordinates, generated contracts, CSS/theme dependencies, backend configuration, external environment assumptions, IBM i services, Calcite/Avatica APIs, Jena/SHACL resources, and graph/editor runtime libraries.

#### IR-SPEC-10 Offline implementation material

Implementation-ready means offline cold implementation is possible. The local material must include:

- [ ] prose technical background;
- [ ] concrete code templates;
- [ ] DTO/API examples;
- [ ] fixtures/seed data;
- [ ] failure examples;
- [ ] tests/examples;
- [ ] domain invariants;
- [ ] library lifecycle details.

External links may be citations only. They cannot be required to implement.

#### IR-SPEC-11 Preset acceptance criteria

Preset ACs must exist before implementation starts:

```text
- [ ] AC-<SLICE>-001: Specific observable behavior.
```

Each AC must map to controls/commands/files/tests. Subjective ACs such as “looks good” are invalid.

#### IR-SPEC-12 Verification commands and evidence

The spec or packet must name exact commands and expected outcomes, including expected blockers where a product remains intentionally blocked. UI specs must include browser/E2E or screenshot review requirements when user-visible layout is affected.

#### IR-SPEC-13 Code review, telemetry, and incident discipline

Executable implementation-ready work must require `code-review.md`, `telemetry.md`, `progress.md`, `verification.md`, `handoff.md`, and `manifest.lock`. Telemetry records failed, rejected, incomplete, or rewritten implementation incidents with root cause, preventability, whether planning was incomplete, and corrective action.

#### IR-SPEC-14 Explicit N/A rule

Any omitted category must be explicitly marked:

```text
N/A: no UI because this is backend-only.
N/A: no SHACL because this is user/session CRUD.
N/A: no generated files because this uses handwritten adapter.
```

Silent omission blocks implementation-ready status.

#### IR-SPEC-15 Evidence chain

A readiness claim must be traceable through:

```text
spec requirement -> control/command/API -> FM row -> implementation diff -> test/e2e/screenshot evidence -> code review verdict -> telemetry disposition
```

If the chain breaks, the correct label is `structured`, `contracted`, `scaffold-only`, `contract-only`, or `blocked`, not `implementation-ready`.


### Zero-trust execution packet gate

A packet may be used for active implementation only when it is zero-trust preflight clean. Zero-trust means the system treats all agent claims as false until local artifacts prove them.

Active implementation packets must include:

- `zeroTrust: enforced` in frontmatter;
- `packet.md`, `verification.md`, `handoff.md`, `progress.md`, `telemetry.md`, `code-review.md`, and `manifest.lock`;
- pre-set AC-* acceptance criteria written before implementation;
- an exact FM-* file manifest with one absolute `/Users/anahum/git/leumitdb/...` file path per row and one action: `create`, `modify`, `delete`, or `verify-only`;
- dependency order and dependency impact matrix;
- concrete UI/control specification when UI is touched;
- state/API ownership rules;
- local technical background and examples sufficient for offline work;
- a code-review gate mapping every AC-* and FM-* row to implementation evidence, verification evidence, incidents, RCA, and final reviewer decision.

Forbidden in an active file manifest:

- broad owned-source globs;
- `modify/create` combined actions;
- `etc.`, `as needed`, `later`, `TBD`, ellipses, or unbounded discovery clauses;
- changed files outside the manifest unless a manifest amendment is recorded before review.

Run the zero-trust packet gate before implementation:

```bash
python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight
tools/ci/check.sh
```

Run the diff conformance gate before code review:

```bash
python3 ApplicationShell/tools/validate-manifest-diff.py --packet <packet.md> --implementation-root /Users/anahum/git/leumitdb --base <base-sha> --head HEAD --include-working-tree
```

A packet with missing `code-review.md`, missing `manifest.lock`, unchecked verified-state AC, a pending review, or unlisted diff is not verified. Historical packets that do not pass `--strict-all` are slice evidence only and cannot contribute to product-readiness rollup.

### Product-readiness gate for implementation roots

A repository, implementation root, or app may not be called `implementation-ready`, `implemented`, or `verified` from packet evidence alone. Product readiness is a stricter gate above slice readiness.

A product implementation is **product-ready** only when all of these are true:

- unauthenticated launch shows a real login screen, not a fixture activity;
- login calls the implementation backend auth endpoint and stores/uses the real session/CSRF behavior;
- authenticated launch calls `/api/leumitdb/me` or equivalent current-user endpoint before rendering protected activities;
- logout clears the server session and returns to unauthenticated state;
- the shell mounts an activity registry, not a single contribution as the whole app;
- user administration, connection profiles, metadata catalog, and virtual database activities are reachable through product navigation when authorized;
- the primary app path has no hardcoded fixture state such as `const virtualDatabaseState` in the production entrypoint;
- frontend API adapters or generated clients exist for every backend API the shell claims to use;
- test/debug probes are not visible as production UI labels or panels;
- primary user journeys are covered by Playwright or an equivalent browser E2E gate: login, current-user bootstrap, user admin, connection profile, metadata catalog, virtual database, and logout;
- product screenshots at 1440px and 1920px pass a visual sanity review: no overlapping controls, clipped primary content, dead empty panels, debug leakage, unreadable columns, or inaccessible primary actions.

If this gate fails, slice packets may remain `slice-verified`, but the implementation root must be reported as `product-blocked` or `product-invalidated`. A dashboard must not aggregate slice verification into a product-readiness claim.

### Product-readiness validator

For LeumitDB, run the product gate with:

```bash
python3 tools/product-readiness/validate-product-readiness.py --implementation-root implementations/leumitdb
tools/ci/check.sh
```

A clean metadata/readiness report without `--strict-product-readiness` is not sufficient evidence for product readiness.

### Readiness ladder

| Level | Entry criteria | Exit criteria |
|---|---|---|
| `draft` | Intent is recorded, even if scope is incomplete. | Required metadata exists; purpose, owner, boundary, and reading location are stated; `implementationDeps` and `testingDeps` exist, even when empty. |
| `structured` | The note has metadata, purpose, owner, boundary, state or behavior sections as relevant, and local links in the reading path. | Required specs, contracts, and resources are linked; open gaps are listed with unblock conditions; at least one concrete check is named. |
| `contracted` | Boundary behavior is covered by a contract note or contract pack with requirements, acceptance criteria, tests, and artifacts where needed. | Dependencies are classified; fixtures and commands needed by the next slice are known; validators have no strict failures in the touched area. |
| `packet-ready` | The packet satisfies the implementation-ready gate for one slice. It includes the complete offline implementation dossier and leaves no required discovery to the worker. | A worker can begin coding immediately and can identify every file, dependency, fixture, command, and expected behavior before editing. |
| `cold-ready` | Historical/compatibility level for a packet or dependency whose implementation-ready packet has been verified as locally consumable. Do not use it as a weaker synonym for scaffold-ready. | Implementation is complete, generated/manual file boundaries are respected, and the packet acceptance checks pass. |
| `implemented` | The implementation or documentation change exists and its required checks have passed. | No higher level. Regress to the matching lower level if gaps or failing checks are found later. |

### Allowed levels by artifact

| Artifact | Allowed readiness levels |
|---|---|
| Notes and indexes | `draft`, `structured`, `contracted` when they define or consume a boundary, `implemented` when the described behavior exists. |
| Contract packs | `draft`, `structured`, `contracted`, `packet-ready`, `cold-ready`, `implemented` when runtime bindings and checks exist. |
| Implementation roots | `structured`, `packet-ready`, `cold-ready`, `implemented`. Use `draft` only before package/root shape is chosen. |
| Execution packets | `packet-ready`, `cold-ready`, `implemented`. A packet below `packet-ready` is still a plan note, not an execution packet. |

### Relationship to `status:`

`status:` tracks lifecycle and review state. `readiness:` tracks implementation safety.

Rules:

- `status: draft` may still have `readiness: structured` or `readiness: contracted` while review is pending.
- `status: active` does not imply `cold-ready`.
- `status: deprecated` notes do not graduate; link their replacement instead.
- Add or update `readiness:` only when a note is already being edited for readiness, implementation, or gap triage.
- A readiness report may infer `draft` when the field is absent, but it must not mass-edit notes.

### Graduation and non-strict findings

A note, contract pack, implementation root, or packet must not graduate to `cold-ready` while any P0 open gap remains for the slice.

Before graduation:

- strict validator failures in the touched area must be fixed;
- each non-strict validator finding must be fixed or explicitly listed as accepted non-blocking;
- accepted non-blocking findings must include impact, owner, and revisit trigger;
- accepted findings do not hide P0 gaps.

### Readiness labels for status reporting

Use these labels in status answers and implementation maps:

| Label | Meaning | Must not imply |
|---|---|---|
| `scaffold-only` | Folder/files/placeholders exist; useful for orientation only. | Runtime integration, contract binding, or implementation readiness. |
| `contract-only` | Contract pack validates and examples exist. | Generated bindings or consumer implementation. |
| `runtime-spike` | A real library or backend path has been tried in code. | Complete UI/state/domain coverage. |
| `implementation-ready` | The packet-ready implementation gate passes for a bounded slice. | That code has already been written. |
| `implemented` | Code/docs exist and required checks passed. | Independent verification unless `verified` is also recorded. |
| `verified` | An independent verifier reran the named checks and recorded evidence. | Future immunity from regression. |

When a slice has placeholder UI, missing generated files, missing package dependencies, unrunnable tests, or links instead of local curated implementation material, report it as `scaffold-only` or `blocked`, not implementation-ready.

### Full implementation file manifest

An implementation-ready packet must include a complete file manifest:

- every generated file path, generator command, source contract/schema, and whether the worker may edit it;
- every manual file path, owner, purpose, and allowed edits;
- every fixture, snapshot, seed data file, and unavailable-environment rule;
- every config/build/test file touched by the slice;
- every file intentionally forbidden because it belongs to another packet, generated output, or upstream source;
- every expected deletion, rename, or move;
- every public export/import path created or consumed.

Broad globs are allowed only in planning notes. Implementation-ready packets use exact paths or narrowly bounded directories with a file-by-file manifest.

### Dependency impact analysis

Implementation-ready packets must include a dependency analysis table with these columns:

| Dependency | Class | Version/source | First consumer file | Change impact | Coupled files/tests | Verification command |
|---|---|---|---|---|---|---|

Rules:

- If a dependency changes, the packet states which files, generated outputs, fixtures, tests, docs, and runtime behavior must be revisited.
- Frontend runtime dependencies must name package imports, CSS/theme imports if any, bundler implications, and SSR/browser-only constraints.
- Backend runtime dependencies must name Maven coordinates, package namespaces, Spring wiring, configuration keys, and test fixture implications.
- IBM i dependencies must name QSYS2/SYSTOOLS services, JDBC/JT400 properties, authority assumptions, object types, CCSID/bidi/nullability caveats, and skip/report behavior when an IBM i host is unavailable.
- Calcite/Avatica dependencies must name the exact API surface, type mapping implications, schema/table factory implications, connection URL/driver behavior, and where validation failures surface.
- Dependency analysis is transitive enough for safe edits: “if this changes, this changes as well” must be explicit.

### Concrete UI specification standard

A frontend implementation-ready packet must define UI down to concrete controls:

- shell region and slot: Activity Bar, Primary Side Bar, Editor Area, Secondary Side Bar, Panel, OverlayHost, toast, toolbar, context menu;
- component/control type for every visible element, including the shell primitive wrapper to use;
- labels, icons if known, disabled/read-only/loading/empty/error states, tooltip/help text, aria labels, keyboard shortcuts, focus order, tab stops, and selection behavior;
- exact commands behind buttons, menu items, keyboard shortcuts, drag/drop, graph gestures, editor gestures, and form/table edits;
- dirty-state behavior, save/apply/discard prompts, validation display, operation progress, and failure recovery;
- theme tokens and CSS-variable use; no product-local CSS or raw primitive import unless explicitly allowed;
- responsive/resizing behavior, scroll containers, panel placement, overlay behavior, and status indicators;
- test ids or selector catalog entries for every behavior-bearing control.

“Render a graph/table/code editor” is not a UI spec. The packet must say which concrete host, controls, adapters, callbacks, and shell state transitions implement it.

### Frontend state-management dossier

A frontend implementation-ready packet must classify every state item:

- component state;
- shell store;
- server state cache;
- backend saved data;
- operation/progress state;
- generated contract DTO state;
- third-party runtime state such as CodeMirror `EditorState`/`EditorView` or React Flow viewport/node/edge state.

For each state item, the packet names owner, initialization, update path, persistence policy, reset behavior, undo/dirty behavior when relevant, and tests.

For CodeMirror 6, the packet must specify:

- packages/imports;
- `EditorState` creation;
- `EditorView` lifecycle and cleanup;
- document text bridge;
- read-only/editable flags;
- language extensions;
- completion source registration;
- lint/diagnostic mapping;
- issue marker/range mapping;
- selection/range secondary-selection mapping;
- theme extension from shell CSS variables;
- command keymaps and save/format/run behavior.

For React Flow / Graphtool-derived graph surfaces, the packet must specify:

- packages/imports;
- graph instance/projection shape;
- node/edge/handle types;
- layout/session state split;
- viewport/pan/zoom controls;
- background/minimap/control policy;
- selection bridge to shell secondary selection;
- connect/drag/resize/arrange gestures;
- layout-only changes versus backend-changing authoring commands;
- render-adapter props and forbidden adapter powers;
- invalid edge/node/version handling.

For table/form surfaces, the packet must specify whether the slice uses the real TanStack/JSON Forms integration or intentionally stays in a non-ready scaffold state.

### Domain and library background dossier

Implementation-ready packets must include full prose technical background sufficient for a cold worker:

- domain vocabulary and invariants;
- source-to-target data flow;
- boundary contracts and generated DTOs;
- known edge cases and failure modes;
- implementation algorithms in prose and pseudocode;
- concrete library concepts needed by this slice;
- exact examples/templates derived from curated sources;
- how examples map to target files and tests.

For IBM i / Calcite / Avatica slices, the background must include concrete details rather than links:

- IBM i object classes in scope: PF, LF, JLF, IX, table, view, schema/library;
- QSYS2/JDBC metadata query strategy with bind parameters and result columns;
- access-path, dependency, key/constraint, nullability, CCSID, numeric/date/time, `DECFLOAT`, `XML`, `ROWID`, binary, and bidi caveats;
- JT400/JDBC connection properties in scope and out of scope;
- import-scope whitelist behavior and forbidden broad catalog import;
- L0 SQL-visible import result shape and diagnostics;
- Calcite schema namespace mapping, `SchemaFactory`, `SchemaPlus`, `Table`, `ProjectableFilterableTable`, `Statistic`, `RelDataTypeFactory`, and `SqlTypeName` implications where consumed;
- Avatica server/driver URL behavior, connection lifecycle, error propagation, and health/diagnostic surfaces.

If a packet cannot provide this background offline, it is not implementation-ready.

## State Standard

Use four state buckets:

| Bucket | Owner | Examples |
|---|---|---|
| Component state | component | input draft, hover, open menu, local dirty flag |
| Shell store | SemanticShell frontend | active activity, primary selection, secondary selection, layout sizes, panel state, overlay stack |
| Server state cache | query client | loaded resources, command results, validation lists, projections |
| Backend saved data | backend | users, profiles, catalogs, virtual databases, saved states |

Rules:

- Keep component state local until another shell region needs it.
- Do not duplicate server data in shell store.
- Backend-changing actions go through command runtime or explicit typed API for simple CRUD.
- Workbench navigation is SPA-internal in current scope.

## Event Standard

Use a small typed frontend event bus for notifications between decoupled shell parts.

Use it for:

- activity changed;
- primary/secondary selection changed;
- command lifecycle notice;
- overlay request;
- panel focus request;
- toast request;
- operation progress/log events.

Do not use it for:

- app data storage;
- replacing query invalidation;
- hidden workflows;
- persisted behavior that breaks if an event listener is missing.

## Contract-Pack Standard

A contract pack is the cold-implementation-ready form for a boundary contract. Use it when one contract needs machine-readable files, examples, tests, generated bindings, or an explicit gap list.

### Folder shape

```text
ApplicationShell/<Bundle>/04-contracts/<contract-name>/
  spec.md
  requirements.md
  schemas/
  api/
  commands/
  persistence/
  examples/
  tests/
  codegen/
  open-gaps.md
```

Use `open-gaps/` instead of `open-gaps.md` only when one pack needs several gap files. Only create folders that contain real files. `spec.md` is always required.

### Contract methodology standard

ApplicationShell borrows the contract-kernel method from `ApplicationShell/SemanticShell/04-contracts/contract-kernel`: keep the contract bundle, requirement inventory, examples, tests, and open gaps together so a cold worker can trace intent to artifacts. ApplicationShell borrows the method only; it does not import stale DTO assumptions from older `ApplicationShell/docs/specs` content.

Bundle discipline:

- `spec.md` defines purpose, boundary, owner, artifact map, validation semantics, and cold-ready status.
- `requirements.md` records stable `REQ-` requirement lines and `AC-` acceptance-criterion lines for the pack.
- `examples/` contains concrete valid and invalid payloads or sequences that exercise the requirements.
- `tests/` contains `TEST-` scenario lines, fixtures, and expected outcomes.
- `open-gaps.md` or `open-gaps/` records only unresolved issues with owner, impact, and unblock condition.

Traceability rules:

- Requirement ids start with `REQ-` and describe durable behavior or contract obligations.
- Acceptance ids start with `AC-` and either name the parent `REQ-` id or appear under that requirement heading.
- Test ids start with `TEST-` and name the `REQ-` or `AC-` id they verify, unless the entire test subsection is scoped by a requirement heading.
- `spec.md` links or mentions `requirements.md`.
- Implementation plans must not add new contract behavior unless the pack first has a corresponding `REQ-`, at least one `AC-`, and at least one `TEST-`.

Validation stages:

1. Structural validation: folder shape, metadata, required artifact categories, UTF-8 text, JSON/YAML authoring checks, same-name index links, and forbidden wording.
2. Methodology validation: `requirements.md` exists, includes `REQ-` and `AC-` lines, `tests/` includes at least one `TEST-` line, and `spec.md` points back to `requirements.md`.
3. Artifact semantic validation: the first-pass local gate runs after methodology validation with `python3 ApplicationShell/tools/validate-contract-artifacts.py`. It checks schema references and supported keyword shape, inferred example/schema validation, OpenAPI references, command artifact references, and persistence DDL by coarse scan. It uses strict failures only when the validator can prove the issue; unmapped examples are reported as non-strict findings.
4. Deeper cross-artifact validation: full JSON Schema dialect validation, full OpenAPI parsing, command/result/error model agreement, and persistence/API/read-model agreement.
5. Binding/runtime validation: generated TypeScript/Java bindings compile, backend handlers accept the declared command arguments/results, and no-mock fixtures prove preview/apply behavior.

### `spec.md` requirements

`spec.md` uses normal spec metadata plus:

```yaml
contractKind: schema | api | command | persistence | mixed
```

Use `mixed` only when one pack intentionally carries more than one boundary shape.

`spec.md` must state:

- purpose and boundary;
- owner;
- inputs and outputs;
- validation rules;
- error shape or failure mapping;
- version convention when the boundary is versioned;
- artifact map listing each included folder and file;
- cold-ready checklist result.

### Required artifact types

| `contractKind` | Required artifact folders | Optional artifact folders |
|---|---|---|
| `schema` | `schemas/`, `examples/`, `tests/` | `codegen/`, `open-gaps` |
| `api` | `api/`, `examples/`, `tests/` | `schemas/`, `codegen/`, `open-gaps` |
| `command` | `commands/`, `examples/`, `tests/` | `schemas/`, `codegen/`, `open-gaps` |
| `persistence` | `persistence/`, `examples/`, `tests/` | `schemas/`, `codegen/`, `open-gaps` |
| `mixed` | `examples/`, `tests/`, plus the concrete boundary folders used | `codegen/`, `open-gaps` |

Artifact folder meanings:

- `schemas/`: JSON Schema, SHACL, SQL DDL, or typed model schemas.
- `api/`: OpenAPI files, route tables, request/response contracts.
- `commands/`: command ids, input/result files, lifecycle and validation rules.
- `persistence/`: saved data shape, migrations, indexes, retention and compatibility notes.
- `examples/`: valid and invalid examples that match the machine-readable artifacts.
- `tests/`: contract test cases, fixtures, and expected validation results.
- `codegen/`: generated binding config or generated output checked into the pack.
- `open-gaps.md` or `open-gaps/`: only concrete unresolved issues with owner, impact, and unblock condition.

### JSON Schema and OpenAPI conventions

- JSON Schema files use draft `2020-12` unless a consumer requires another draft.
- OpenAPI files use `3.1.0` unless a consumer requires `3.0.x`.
- Machine-readable examples must parse as JSON or as the strict YAML subset accepted by the local validator.
- YAML validation uses Python stdlib only. It checks indentation, key/list shape, tabs, brackets, and common authoring errors; it is not a full YAML parser.

### Cold-ready checklist

A pack is cold-ready when:

- `spec.md` names the contract kind and maps every artifact file;
- `requirements.md` contains durable `REQ-` and `AC-` lines;
- required artifact folders exist and contain real files;
- JSON and YAML artifacts parse under the local validator;
- examples cover at least one valid case and one failure case when the boundary has validation;
- tests describe exact `TEST-` scenario(s), command(s), fixture(s), and expected result(s);
- generated bindings, if present, identify the command used to regenerate them;
- `open-gaps.md` or `open-gaps/` is absent, or contains only concrete gaps with an unblock condition;
- no stub text, TODO/TBD markers, or forbidden wording remains.

### Old note index rule

When a same-name folder is created beside an existing `04-contracts/<contract-name>.md` note, keep the note as an index instead of deleting it. The index should link to `[[ApplicationShell/<Bundle>/04-contracts/<contract-name>/spec.md]]` and list the pack artifacts. Do not duplicate the pack contents in the index.


## Required Metadata

Every spec note in `ApplicationShell/SemanticShell` and `ApplicationShell/LeumitDB` uses YAML frontmatter with these fields:

```yaml
id: stable-spec-id
status: draft
kind: product | glossary | flow | architecture | contract | frontend | backend | adapter | quality | decision | diagram | index | resource
owner: SemanticShell | LeumitDB | ApplicationShell
implementationDeps: []
testingDeps: []
```

### implementationDeps

Specs, contracts, components, services, or source materials that must exist before this spec can be implemented without guessing.

A contract can be an implementation dependency.

### testingDeps

Concrete implemented/running things needed to test the behavior end-to-end with no mocks.

For E2E behavior, contracts alone are not sufficient testing dependencies.

### Dependency format

Use vault-relative paths for spec dependencies when possible:

```yaml
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
```

Use short concrete phrases only when the dependency is outside the vault or environment-specific:

```yaml
testingDeps:
  - reachable IBM i test server/profile available
```

### Dependency classification

Classify each dependency in the note body when the class is not obvious from the path. Keep YAML arrays concise and vault-relative where possible.

| Class | Use | Typical field |
|---|---|---|
| Spec dependency | Flow, state, architecture, frontend, backend, adapter, quality, or decision note needed before implementation. | `implementationDeps` |
| Contract dependency | Contract note or contract pack needed for boundary behavior, generated bindings, or validation. | `implementationDeps`; `testingDeps` only when executable checks or runtime bindings exist. |
| Resource dependency | Local resource note that curates external material for implementation or testing. | `implementationDeps` |
| Fixture dependency | Test data, sample payloads, saved states, catalogs, or no-mock setup needed to run checks. | `testingDeps` |
| Package/runtime dependency | Installed package, frontend/backend workspace, generator, database, or service process needed to build or run. | `testingDeps`; `implementationDeps` only when code imports it directly. |
| External environment dependency | IBM i server/profile, network, credentials, or other non-vault environment requirement. | `testingDeps` |

Rules:

- Prefer vault-relative paths for specs, contract packs, resource notes, and fixture files.
- Use short concrete phrases only for package/runtime and external environment dependencies that are not represented by vault files.
- Do not list a contract alone as a no-mock E2E testing dependency; name the executable runtime, fixture, or check as well.
- Empty arrays are allowed when a useful dependency is unknown; do not invent dependencies.

### Empty arrays

Use empty arrays when a high-level note has no useful dependency or when the dependency is not yet known. Do not invent dependencies.

## Bundles

- `SemanticShell` defines reusable generic behavior.
- `LeumitDB` defines the first product that consumes SemanticShell.

The same metadata and resource rules apply to both bundles. Backend specs may use the backend-specific workspace shape below, but non-backend SemanticShell and LeumitDB sections use the same section-level resource folders, resource fields, leaf/compilation split, local links, and quality checks.

## Rules

- SemanticShell is product-neutral.
- LeumitDB contains product-specific virtual database, IBM i, Calcite, Avatica, and management details.
- Product-specific terms do not appear in SemanticShell.
- Adapters may return proposed work, but they do not directly change saved application data.
- Saved data changes go through commands and backend validation.
- Manual save/restore is the current recovery mechanism.
- Settings use the shell overlay host, not explorer trees.
- Workbench state is SPA-internal; no workbench URL router in core current scope.

## Cold Execution Packet Template

Use this template only for one narrow implementation slice. A packet starts at `packet-ready` and graduates to `cold-ready` only after the graduation rules above are satisfied.

````md
---
id: <stable-packet-id>
status: draft
kind: plan
owner: ApplicationShell | SemanticShell | LeumitDB
readiness: packet-ready
implementationDeps:
  - ApplicationShell/<Bundle>/<path-to-spec-or-contract>
testingDeps:
  - <fixture-or-runtime-dependency>
---

# <Slice Name> Cold Execution Packet

## Slice goal

- <one outcome>
- Out of scope: <explicit exclusions>

## Owned files

- `<path>`

## Forbidden files

- `<path-or-glob>`

## Consumed specs/contracts/resources

| Class | Link | Required use |
|---|---|---|
| spec | [[ApplicationShell/<Bundle>/<path>]] | <behavior used> |
| contract | [[ApplicationShell/<Bundle>/04-contracts/<pack>/spec]] | <boundary used> |
| resource | [[ApplicationShell/<Bundle>/<section>/resources/<note>]] | <implementation detail used> |

## Implementation file manifest

| Path | Kind | Owner | Edit policy | Purpose | Coupled files/tests |
|---|---|---|---|---|---|
| `<path>` | generated/manual/config/fixture/test | <owner> | edit/generate/forbidden | <purpose> | <if this changes, also update> |

## Dependency classification

| Dependency | Class | Field | Notes |
|---|---|---|---|
| [[ApplicationShell/<Bundle>/<path>]] | spec | `implementationDeps` | <why needed> |
| `<runtime or environment>` | package/runtime or external environment | `testingDeps` | <why needed> |

## Dependency impact analysis

| Dependency | Class | Version/source | First consumer file | Change impact | Coupled files/tests | Verification command |
|---|---|---|---|---|---|---|
| `<dependency>` | <class> | <version/source> | `<path>` | <what changes if this changes> | `<paths>` | `<command>` |

## Generated files

- `<path>` — generated by `<command>`; do not edit manually.

## Manual files

- `<path>` — edited by the worker.

## Concrete UI specification

| Region/control | Concrete component | Label/text | States | Command/event | State owner | Test id |
|---|---|---|---|---|---|---|
| <region/control> | <shell primitive/runtime host> | <label> | loading/empty/error/disabled/dirty | <command/event> | <state bucket> | <selector> |

## State-management specification

| State item | Bucket | Owner | Init source | Update path | Persist/reset policy | Tests |
|---|---|---|---|---|---|---|
| <state> | component/shell/server/backend/operation/runtime | <owner> | <source> | <command/event/API> | <policy> | <test> |

## Runtime/library integration templates

Include complete local templates or snippets for the slice. Do not leave links, stubs, or "see docs" instructions.

### Frontend runtime template

```ts
// Exact adapted implementation template for this slice.
```

### Backend/domain template

```java
// Exact adapted implementation template for this slice, when backend code is in scope.
```

## Technical background dossier

- Domain vocabulary:
- Invariants:
- Source-to-target data flow:
- Library concepts used:
- IBM i / Calcite / Avatica details, when in scope:
- Edge cases and failure modes:
- Algorithm/pseudocode:

## Fixtures

- `<path-or-setup>`

## Commands

```bash
<command>
```

## Acceptance checks

- [ ] <check and expected result>
- [ ] No P0 open gaps remain for this slice.
- [ ] Non-strict validator findings are fixed or listed below as accepted non-blocking.

## Accepted non-blocking findings

| Finding | Impact | Owner | Revisit trigger |
|---|---|---|---|
| <finding> | <impact> | <owner> | <trigger> |

## Merge and handoff notes

- Changed files:
- Follow-up gaps:
- Risks:
````

## Enforcement Standard

A rule that says "must not" should identify one of:

- a lint check;
- a contract validation check;
- a component test;
- an E2E assertion;
- a backend validation check.

If none exists yet, add a named check in the relevant `08-quality` spec.

Run the local resource-standard gate from the vault root:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py
```

The command covers `ApplicationShell/SemanticShell` and `ApplicationShell/LeumitDB` by default. It checks required metadata, resource metadata, leaf/compilation source rules, raw upstream path leakage, wikilink resolution, no-dump heuristics, and forbidden wording.

Run the local contract-pack gate from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-packs.py
```

The command covers contract pack folders under `ApplicationShell/SemanticShell/04-contracts` and `ApplicationShell/LeumitDB/04-contracts` by default. It checks `spec.md`, required artifact folders by `contractKind`, JSON/YAML syntax, empty files, stub text, same-name index links, and forbidden wording.

Run the local contract-methodology gate from the vault root:

```bash
python3 ApplicationShell/tools/validate-contract-methodology.py
```

The command covers contract pack folders under `ApplicationShell/SemanticShell/04-contracts` and `ApplicationShell/LeumitDB/04-contracts` by default. It checks `requirements.md`, `REQ-` and `AC-` lines, `TEST-` lines under `tests/`, and a `spec.md` reference to `requirements.md`.

Run the local artifact semantic validation gate from the vault root after methodology validation:

```bash
python3 ApplicationShell/tools/validate-contract-artifacts.py
```

The command covers contract pack folders under `ApplicationShell/SemanticShell/04-contracts` and `ApplicationShell/LeumitDB/04-contracts` by default. It is a first-pass validator: strict failures are used only when provable, and unmapped examples are reported as non-strict findings.



## Local Resource Standard

Specs must be self-sufficient. Implementation-bearing specs link local resource notes, not raw upstream paths.

### Resource folder rule

Every numbered bundle section has a shared resource folder:

```text
ApplicationShell/<Bundle>/<NN-section>/resources/
```

Use the resource folder closest to the spec that consumes the material. Cross-section links are allowed when one local resource is shared by several specs.

This rule is not backend-only. Examples:

```text
ApplicationShell/SemanticShell/03-architecture/resources/
ApplicationShell/SemanticShell/05-frontend/resources/
ApplicationShell/LeumitDB/03-architecture/resources/
ApplicationShell/LeumitDB/05-frontend/resources/
ApplicationShell/LeumitDB/06-backend/resources/
```

Subfolders are expected when a topic has multiple source files:

```text
ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-instance.md
ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
```

### Backend per-spec directory rule

Backend specs can be large enough to need their own resource workspace. Use this shape for new or migrated `ApplicationShell/LeumitDB/06-backend` implementation specs:

```text
ApplicationShell/LeumitDB/06-backend/<spec-name>/
  spec.md
  resources/
    README.md
```

Shared backend material stays at:

```text
ApplicationShell/LeumitDB/06-backend/resources/
```

Spec-local resources link shared resources with wikilinks instead of repeating them.

The spec-local `resources/README.md` should list:

- main spec;
- local compilation resources;
- shared resources used;
- expected implementation files;
- expected test files.

### Resource levels

Use `resourceLevel` to separate direct source curation from local synthesis.

| Level | Meaning | Source fields |
|---|---|---|
| `leaf` | Curates one upstream source file, page, class, package page, schema file, or material note. | exactly one `sourcePath`; no `sourceResources` |
| `compilation` | Combines local resource notes for one implementation or test need. | no `sourcePath`; one or more `sourceResources` wikilinks/paths |

A compilation resource may combine several leaf resources, but it must not cite raw upstream paths directly.

### Resource type taxonomy

Use the narrowest useful `resourceType`:

| Type | Use |
|---|---|
| `library-reference` | JT400, Calcite, Avatica, Spring, Jena, React Flow, CodeMirror, or similar API usage |
| `ibmi-doc-reference` | IBM i catalog behavior, QSYS2 views, JDBC metadata behavior, SQL-visible object rules |
| `implementation-snippet` | Curated code excerpt or adapted code pattern from JETv3 or another repo |
| `material-adaptation` | Curated and adapted prose from local material packs |
| `schema-reference` | SQL schema, JSON schema, RDF/SHACL shape, Avatica metadata shape, or config shape |
| `contract-reference` | DTO, API, command, event, or UI binding contract shape |
| `contract-implementation` | Implementation of a declared contract |
| `test-fixture` | Test data, fixture setup, external service setup, or no-mock test note |
| `implementation-guide` | Local compilation used to implement one spec |

### Curation modes

Use `curationMode` to say what the note does:

| Mode | Use |
|---|---|
| `api-usage` | Names the exact calls/classes and how the spec uses them |
| `adapted-summary` | Rewrites broad ApplicationShell/docs/materials into project-specific rules |
| `code-snippet` | Keeps a small relevant snippet or adapted implementation pattern |
| `mapping` | Maps source concepts to spec concepts or target implementation types |
| `synthesis` | Combines local resources into a spec-specific implementation guide |
| `fixture` | Defines test setup or sample data |

### Resource scope

Use `resourceScope` to guide navigation:

| Scope | Location |
|---|---|
| `shared` | section-level `resources/` folder used by several specs |
| `spec-local` | `<spec-name>/resources/` used by one spec directory |

### Leaf one-source rule

Each leaf resource note references exactly one original source in `sourcePath`.

Allowed:

```yaml
resourceLevel: leaf
sourcePath: <single-source-file-or-url>
```

Forbidden:

```yaml
sourcePath: <directory-path>
sourcePath: <source-a>; <source-b>
sourcePath:
  - <source-a>
  - <source-b>
```

If a spec needs five files, create five leaf resources under a topic subfolder and link them from a compilation resource or from the spec.

### Compilation source rule

Compilation resources do not use `sourcePath`. They link local resources only.

Allowed:

```yaml
resourceLevel: compilation
sourceResources:
  - ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
  - ApplicationShell/LeumitDB/06-backend/resources/ibmi/qsys2/syscolumns.md
```

Forbidden:

```yaml
resourceLevel: compilation
sourcePath: <raw-upstream-source>
sourceResources:
  - <raw-upstream-source>
```

### Curation rule

Resource notes adapt source material for these specs. They are not a place to dump donor files or broad docs.

Allowed:

- short adapted type shapes;
- small relevant snippets;
- keep/drop bullets;
- mapping notes;
- implementation cautions;
- links to consuming specs;
- compilation from local resources.

Forbidden:

- full donor file copies;
- verbatim documentation dumps;
- multiple `## Source` sections in one note;
- raw path lists in the body;
- package-specific code copied without explaining what is kept, dropped, and adapted.

### Resource note metadata

Resource notes use normal required frontmatter plus resource fields.

Leaf example:

```yaml
id: resource-stable-id
status: draft
kind: resource
owner: SemanticShell | LeumitDB | ApplicationShell
resourceLevel: leaf
resourceType: library-reference | ibmi-doc-reference | implementation-snippet | material-adaptation | schema-reference | contract-reference | contract-implementation | test-fixture
curationMode: api-usage | adapted-summary | code-snippet | mapping | fixture
resourceScope: shared | spec-local
sourceKind: vault-material | external-repo | web-doc | library-doc | generated
sourcePath: <single-source-file-or-url>
sourceVersion: <optional-version-or-empty>
accessedDate: <optional-YYYY-MM-DD-or-empty>
relatedSpecs:
  - ApplicationShell/.../spec.md
targetImplFiles:
  - <target-impl-file-or-package>
targetTestFiles:
  - <target-test-file-or-suite>
implementationDeps: []
testingDeps: []
```

Compilation example:

```yaml
id: resource-stable-id
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
  - ApplicationShell/LeumitDB/06-backend/resources/ibmi/qsys2/syscolumns.md
relatedSpecs:
  - ApplicationShell/LeumitDB/06-backend/<spec-name>/spec.md
targetImplFiles:
  - <target-impl-file-or-package>
targetTestFiles:
  - <target-test-file-or-suite>
implementationDeps: []
testingDeps: []
```

### Resource note body

Leaf resources should contain:

```text
# Name
Purpose
Source scope
What to keep
What to drop
Adapted spec shape
Use in specs
Open gaps
```

Compilation resources should contain:

```text
# Name
Purpose
Inputs
Combined rule/model
Implementation notes
Testing notes
Use in specs
Open gaps
```

For general resource notes, prefer focused usable snippets or adapted type shapes over broad donor dumps. For an implementation-ready packet, this preference no longer permits incompleteness: every code example/template needed by the slice must be copied, derived, or adapted into the packet dossier or a packet-owned implementation guide so the worker does not need upstream links or donor repo inspection.

### Link rule

An implementation-bearing spec may mention an original source path only inside a local leaf resource note. The spec body and `implementationDeps` should link local resource notes.

Allowed in a spec:

```md
- [[ApplicationShell/LeumitDB/03-architecture/resources/l0/import-flow-algorithm]]
```

Avoid in a spec:

```md
- <raw-materials-path>
- <raw-external-repo-path>
```

### Resource quality check

The spec check should fail when a resource note:

- is missing `resourceLevel`, `resourceType`, `curationMode`, or `resourceScope`;
- has `resourceLevel: leaf` and does not have exactly one `sourcePath` value;
- has `resourceLevel: leaf` and also has `sourceResources`;
- has `resourceLevel: compilation` and has `sourcePath`;
- has `resourceLevel: compilation` and has no `sourceResources`;
- has `sourceResources` entries that are not local resource notes;
- points `sourcePath` at a broad directory when a single file/page is available;
- contains `## Source` sections with raw paths;
- uses `transcriptionStatus: full` without an explicit narrow reason approved in the resource note;
- is linked by an implementation-bearing spec but has no `What to keep` section for leaf resources or no `Inputs` section for compilation resources;
- lives under a migrated `ApplicationShell/LeumitDB/06-backend/<spec-name>/resources/` folder that has no sibling `resources/README.md`.

## Folded Spec-System Authority (2026-05-22)

The former `ApplicationShell/docs/specs/**` tree is no longer an active spec system. Its owner-specific bundles were reconciled into the owning ApplicationShell areas:

- Reusable platform specs live in [[ApplicationShell/SemanticShell/README.md]].
- LeumitDB and IBM i / Calcite / Avatica / JT400 / Jena specs live in [[ApplicationShell/LeumitDB/README.md]].
- The IBM i Calcite Virtual DB package bundle lives in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db.md]].
- The contract-kernel method lives in [[ApplicationShell/SemanticShell/04-contracts/contract-kernel.md]].
- Command runtime semantics live in [[ApplicationShell/SemanticShell/06-backend/command-runtime.md]].
- Current implementation guardrails remain authoritative in [[ApplicationShell/implementation-guardrail-authority.md]].

Do not add active specs under `ApplicationShell/docs/specs/**`. That path represents the removed duplicate spec system. New specs must be placed under the owning area (`SemanticShell`, `LeumitDB`, or an explicit root-level ApplicationShell governance note).
