---
id: leumitdb-e2e-screen-model
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md
  - ApplicationShell/SemanticShell/05-frontend/test-selectors.md
testingDeps: []
---

# E2E Screen Model

This file describes screens in testable terms. It consumes [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|Workbench Visual Contract]] for shell layout, density, icon, theme, typography, and selector rules.

## Selector Convention

The stable names in this file are LeumitDB product stable IDs for non-command elements and records. Implementations use shell structural selectors plus product attributes for dynamic records.

Command buttons use the shell command selector and always put action identity in `data-command-id`:

```text
data-testid="shell.command.button"
data-command-id="<command-id>"
```

Shell-level selector rules live in [[ApplicationShell/SemanticShell/05-frontend/test-selectors]]. Selector manifests and conformance checks can come when frontend implementation exists. This file does not require a Playwright project now.

## Shared Shell Rules

```text
ActivityBar -> switches activity
ExplorerPane -> tree of manageable items for current activity
EditorArea -> contextual editor surface for selected tree node
SecondarySideBar -> contextual details for selected item inside editor
Panel -> output and command results when explicitly opened
OverlayHost -> login, confirm, settings, save-state modal
```

Rules:

- one pane has one responsibility;
- no settings nodes in explorer;
- no status nodes in explorer;
- input SQL names are editor properties, not explorer rows;
- imported indexes are table details, not explorer rows.

## Login Screen

Visible elements:

```text
username input
password input
Sign in button
error text area
```

E2E stable names:

```text
login.username
login.password
shell.command.button + data-command-id="leumitdb.auth.login"
login.error
```

## Connections Activity

Explorer rows:

```text
connectionProfile: PROD
connectionProfile: TEST
```

Editor for selected profile:

```text
name input
host input
defaultSchema input
tlsEnabled switch
IBM i username input
IBM i password input
Test connection button
Connect button
Disconnect button
Save profile button
Delete profile button
runtime section with active status and last result
```

E2E stable names:

```text
activity.connections
connections.explorer.profile.PROD
connectionProfile.name
connectionProfile.host
connectionProfile.defaultSchema
connectionProfile.tlsEnabled
connectionProfile.ibmiUsername
connectionProfile.ibmiPassword
shell.command.button + data-command-id="leumitdb.connections.testConnection"
shell.command.button + data-command-id="leumitdb.connections.connect"
shell.command.button + data-command-id="leumitdb.connections.disconnect"
shell.command.button + data-command-id="leumitdb.connections.saveProfile"
shell.command.button + data-command-id="leumitdb.connections.deleteProfile"
connectionProfile.status
```

## Metadata Catalog Activity

Explorer rows:

```text
metadataSet: Claims L0
schemaNamespace: Claims
importedTable: BILLING.CLAIMS
importedView: BILLING.CLAIM_VIEW
```

Metadata set editor (`metadataSet.graph`):

```text
L0 metadata graph
schema grouping nodes
imported table/view nodes
relationship edges
input SQL names inspector/table
Add input SQL name command
New namespace command
Import metadata command
Refresh metadata command
Arrange schema command
blocking issue banner only when current action is blocked
```

Imported table editor:

```text
object header
column table
key tuple table
L0 relationships table for selected object
Refresh metadata command
```

E2E stable names:

```text
activity.metadataCatalog
metadataCatalog.newSet
metadataCatalog.explorer.set.claims-l0
metadataCatalog.explorer.namespace.claims
metadataCatalog.explorer.table.BILLING.CLAIMS
metadataSet.name
metadataSet.graph
metadataSet.inputSqlNames
shell.command.button + data-command-id="leumitdb.metadata.addInputSqlName"
shell.command.button + data-command-id="leumitdb.metadata.newNamespace"
shell.command.button + data-command-id="leumitdb.metadata.importMetadata"
shell.command.button + data-command-id="leumitdb.metadata.refreshMetadata"
shell.command.button + data-command-id="leumitdb.metadata.arrangeSchema"
importedTable.columns
importedTable.keyTuples
importedTable.l0Relationships
```

## Virtual Databases Activity

Explorer rows:

```text
virtualDatabase: claims
L1 Mappings grouping row
l1Object: CLAIMS
l1Object: MEMBERS
Augmented Schemas grouping row
vdbSchemaNamespace: BILLING
l2Object: CLAIMS_ENRICHED
l3SavedQuery: CLAIM_SUMMARY
```

Virtual database editor (`virtualDatabase.form`):

```text
name input
L1 mapping summary table marked UI only
L2/L3 schema namespace summary table
Compile button
Publish button
blocking issue banner only when current action is blocked
```

L1 mapping editor (`l1Object.fieldsTable`):

```text
source L0 SQL name
field mapping table
Preview 200 button
Discover ranges button
text fields disabled for range discovery
Preview Results panel tab
Field Ranges panel tab
```

L2 object editor (`l2Object.fieldsTable` / `l2Object.graph` / `l2Object.sql`):

```text
variant switcher Fields | Graph | SQL | Preview
field/expression table
join graph over L1/L2 inputs
SQL code editor when SQL-backed
Preview 200 button
Preview Results panel tab
```

L3 saved query editor (`l3SavedQuery.sql`):

```text
SQL code editor
Save button
Compile button
Preview 200 button
Preview Results panel tab
```

E2E stable names:

```text
activity.virtualDatabases
virtualDatabases.new
virtualDatabases.explorer.vdb.claims
virtualDatabases.explorer.l1Object.CLAIMS
virtualDatabases.explorer.vdbSchemaNamespace.BILLING
virtualDatabases.explorer.l2Object.CLAIMS_ENRICHED
virtualDatabases.explorer.l3SavedQuery.CLAIM_SUMMARY
shell.command.button + data-command-id="leumitdb.virtualDatabase.compile"
shell.command.button + data-command-id="leumitdb.virtualDatabase.publish"
l1Object.fieldsTable
shell.command.button + data-command-id="leumitdb.virtualDatabase.preview200"
shell.command.button + data-command-id="leumitdb.virtualDatabase.discoverRanges"
vdbSchemaNamespace.objectsTable
vdbSchemaNamespace.fieldsTable
vdbSchemaNamespace.graph
l2Object.fieldsTable
l2Object.graph
l2Object.sql
shell.command.button + data-command-id="leumitdb.virtualDatabase.preview200"
l3SavedQuery.sql
shell.command.button + data-command-id="leumitdb.virtualDatabase.preview200"
panel.previewResults
panel.fieldRanges
```

Assertions:

```text
L1 mappings are selectable and previewable in UI
L1 mappings are not exposed in copied Avatica URL/published schema output
Preview 200 never renders more than 200 result rows
Field range discovery is disabled for text fields
Missing active runtime connection disables Preview 200 and Discover ranges
```

## Management Activity

Explorer rows:

```text
serverInstance: Avatica server
savedState: before-claims-change
```

Avatica server editor:

```text
running status
Start server button
Stop server button
published virtual database select
connection profile select
JDBC URL preview
Copy JDBC URL button
```

E2E stable names:

```text
activity.management
management.explorer.server.avatica
avatica.status
shell.command.button + data-command-id="leumitdb.management.startAvatica"
shell.command.button + data-command-id="leumitdb.management.stopAvatica"
avatica.virtualDatabaseSelect
avatica.profileSelect
avatica.jdbcUrl
shell.command.button + data-command-id="leumitdb.management.copyJdbcUrl"
```

## Visual Acceptance

Browser-visible E2E and screenshot review must cover 1440px and 1920px for compact and regular density:

```text
no overlapping controls
no clipped primary command labels unless icon-only fallback is specified
no dead empty panels
no debug labels
table cells truncate with tooltip instead of breaking layout
SecondarySideBar can close and reopen
Panel collapse/expand does not hide primary actions
light/dark/high-contrast-border states keep readable text and focus rings
```


## Diagram reference

- [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]]

## Operation Overlay Assertions

Connection test/connect/disconnect:

```text
OperationDialog opens
background shell interaction is blocked while running
progress or phase label is visible
JT400/JDBC log area is visible
Close is disabled while running
Close is enabled after success or failure
password value is never shown in logs
```

Metadata import/refresh:

```text
OperationDialog opens
determinate progress shows imported/refreshed count when known
latest object label appears when available
log area appends import/refresh lines
EditorArea refreshes metadataSet.graph after success
Panel can show terminal summary
```


## Layout Spec Links

E2E selectors and assertions should stay aligned with:

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout|connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout|metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout|virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout|management-layout]]

## Future No-Mock Smoke Path

This path is a future readiness target after frontend and backend packages exist. It uses runtime fixture packs from [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]] and must not replace missing services with mocks. It does not create or promise a Playwright implementation now.

Fixture prerequisites:

- seeded users and connection profiles from [[ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql|access-ownership-e2e.sql]];
- restored authoring state from [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json|saved-state-v1.json]] when the smoke begins from saved data;
- optional real IBM i `LDBFIX` catalog from [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack|l0-import-fixture-pack]] when metadata import is included;
- published `claims-prod` model from [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json|compiled-model.claims-prod.json]];
- Avatica/JDBC query from [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql|smoke-query.sql]].

Smoke sequence:

```text
login.username -> enter enabled admin fixture user
login.password -> enter local secret value
login.submit -> authenticated shell opens
activity.connections -> connections.explorer.profile.PROD -> connectionProfile.connect
connectionProfile.status -> active/connected result shown
activity.virtualDatabases -> virtualDatabases.explorer.vdb.claims
virtualDatabase.compile -> virtualDatabase.publish -> no blocking banner
activity.management -> management.explorer.server.avatica
avatica.jdbcUrl -> contains /avatica/claims-prod/PROD
avatica.copyJdbcUrl -> copies canonical URL
external JDBC helper -> executes smoke-query.sql through Avatica
panel.previewResults -> bounded result display when preview is part of the run
```

Assertions:

- login uses LeumitDB credentials only; IBM i credentials are never typed in the login screen;
- `connectionProfile.connect` uses the selected user-owned IBM i profile and displays OperationDialog progress;
- copied Avatica URL contains virtual database id and profile name, but no IBM i username/password;
- Avatica query returns through the published runtime model, not through frontend mock data;
- Preview 200 never renders more than 200 result rows.

## No-Mock Skip Policy

- Skip is allowed only when a named prerequisite from [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]] is absent: real IBM i test profile, fixture library, backend package, frontend package, Avatica endpoint, safe database reset approval, or required local secret.
- Skip output must name the missing prerequisite. Silent fallback to mocked APIs is a failure.
- Contract example validation, resource-standard checks, and static UI binding/style checks still run when no-mock smoke is skipped.
- Once prerequisites are supplied, any no-mock smoke failure blocks release for the affected implementation lane.

## Purpose

Define the UI behavior for E2E Screen Model.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when relevant.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Blocking backend failures appear in the owning editor-top banner or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.


## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component.

Applicability: N/A for direct rendered UI component specification.

### Component identity

| Item | Value |
|---|---|
| Component name | N/A — support specification |
| Component type | `support spec` |
| Atomic Design level | system |
| Owner/status | LeumitDB / follows this note frontmatter |
| Reason | This note is a QA/screen-test model and selector convention. It describes expected screens for tests but is not the rendered product component. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] for rendered shell user-management UI; [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] only for non-ownership assertions.
- [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] for connection profile UI.
- [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] for Avatica URL UI.
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]] for Management activity layout.
- [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] for broad contribution visual catalog.

### Reachability and shell placement

N/A: this support note has no route, ActivityBar entry, ExplorerPane node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost behavior, session prerequisite, role visibility, unauthenticated behavior, or unauthorized behavior of its own. The consuming rendered component specs listed above own those details.

### Wireframe

N/A: this support note does not render visible UI. Wireframes are required in the consuming rendered component specs.

### Visual anatomy

N/A: this support note does not define visible slots, labels, icons, toolbar groups, validation regions, progress regions, or status regions. Those are owned by consuming rendered component specs.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no behavior-bearing controls. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered overlay, menu, or popover. | N/A |

### State ownership

N/A for direct rendered state. Any local component state, shell store state, server cache state, backend-saved state, operation/progress state, generated DTO state, or third-party runtime state is owned by the consuming rendered component specs and their implementations. This note may name support assumptions only.

### Command/API map

N/A for direct user or lifecycle actions. This support note may reference command ids or contracts, but consuming rendered component specs must map every visible action to a command/API.

### Validation and security

N/A for direct runtime validation. SHACL/Jena applicability is N/A here unless a consuming semantic model component explicitly invokes it. Permission, CSRF/session, error-code mapping, and no-secret logging requirements must be proven in the consuming rendered component specs.

### Accessibility

N/A for direct ARIA, keyboard, focus, contrast, or reduced-motion behavior because no UI is rendered here. Consuming rendered component specs must define accessibility requirements.

### Design tokens and styling

N/A for direct styling because no UI is rendered here. Consuming rendered component specs must use SemanticShell primitives/tokens and define spacing, typography, color, border/radius/elevation, density, focus, error, and responsive behavior.

### Generated files and dependency links

[[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model#Required generated files manifest — 2026-05-20]] remains the generated-file classification for this QA support note.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Run/inspect E2E selector coverage only after consuming component specs define concrete controls; this note remains a test oracle, not a component implementation contract.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-085`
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

- [ ] AC-IRT-085-001: E2E Screen Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-085-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-085-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-085-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md` plus row `IRT-085` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-085`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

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
| GF-IRT-085-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
