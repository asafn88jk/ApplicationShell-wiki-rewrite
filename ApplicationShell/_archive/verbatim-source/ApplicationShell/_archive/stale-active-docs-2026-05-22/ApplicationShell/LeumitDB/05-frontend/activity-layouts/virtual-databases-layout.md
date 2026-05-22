---
id: leumitdb-virtual-databases-layout
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/LeumitDB/03-architecture/authoring-workbench.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings.md
testingDeps:
  - SemanticShell shell components implemented
  - virtual database authoring backend implemented
  - L1 mapping model implemented
  - L2 object model implemented
  - L3 saved query model implemented
  - preview execution endpoint implemented
  - field enum/range discovery endpoint implemented
  - compile backend implemented
  - publish backend implemented
  - OperationDialog implemented
---

# Virtual Databases Activity Layout

## Purpose

Author virtual databases from the global metadata set and publish compiled L2/L3 schemas to Avatica.

The activity separates three authoring layers:

| Layer | Meaning | Tree exposure | Avatica exposure |
|---|---|---|---|
| L1 mappings | initial Calcite mapping over IBM i/L0 metadata | visible under `L1 Mappings` | not exposed |
| L2 objects | augmented database objects, joins, and projected tables/views over L1/L2 | visible under schema namespaces | exposed after compile/publish |
| L3 saved queries | saved SQL queries over L2/L3 | visible under schema namespaces | exposed after compile/publish |

L1 is usable inside the UI for authoring and preview. It is an input to L2/L3, not a published Avatica schema.

## Local navigation

- Tree and editor behavior: [[ApplicationShell/LeumitDB/05-frontend/virtual-database-tree]].
- Surface bindings: [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]], [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]], [[ApplicationShell/LeumitDB/05-frontend/code-editor-bindings]], and [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]].
- Test selectors and diagrams: [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]], [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]], and [[ApplicationShell/LeumitDB/diagrams/editor-surface-variants]].

## Concrete UI description

Shared and contribution-specific UI details: [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]].

## ActivityBar

Entry:

```text
id: virtualDatabases.activity
label: Virtual Databases
icon: database authoring icon
```

Default selection: first `virtualDatabase` owned by the user, else empty state.

## ExplorerPane

Header:

```text
Virtual Databases
```

No permanent New button appears in the ExplorerPane header.

Tree shape:

```text
My VDBs
  virtualDatabase
    L1 Mappings
      l1Object
    Augmented Schemas
      vdbSchemaNamespace
        l2Object
        l3SavedQuery
Visible VDBs
  virtualDatabase
    Augmented Schemas
      vdbSchemaNamespace
        l2Object
        l3SavedQuery
```

`My VDBs`, `Visible VDBs`, `L1 Mappings`, and `Augmented Schemas` are grouping rows. They are not product domain nodes and do not own editor surfaces.

Rules:

- connections do not appear here;
- settings do not appear here;
- global metadata set is consumed through commands and pickers, not duplicated as a tree;
- L1 mappings are created from the global metadata set;
- L1 mappings may be used by UI authoring, preview, L2 objects, and L3 saved queries;
- L1 mappings are not exposed through Avatica;
- L2 and L3 are Calcite-to-Calcite authoring layers;
- schema namespaces are one-level UI containers for combined L2/L3 organization and Avatica-exposed schema names;
- relationships and field mappings are edited inside L1/L2/L3 editor surfaces, not as tree nodes;
- private VDBs owned by another regular user are not listed;
- public VDBs owned by another user are read-only and usable through Avatica.

Row content:

```text
group label
virtual database name
L1 mapping table/view icon + display name
schema namespace name
L2 object table/view icon + name
L3 saved query icon + name
```

Counts and compile/publish state stay in the editor surface.

Context menu commands:

```text
virtualDatabase owner/admin: updateVirtualDatabase, compileVirtualDatabase, publishVirtualDatabase, saveState, deleteVirtualDatabase
virtualDatabase visible non-owner: cloneVirtualDatabase, copy Avatica URL
l1Object: open mapping editor, preview 200, discover field ranges, delete mapping
vdbSchemaNamespace: updateSchemaNamespace, createL2Object, createL3SavedQuery, deleteSchemaNamespace
l2Object: open table editor, open graph editor, open SQL editor when SQL-backed, preview 200, delete object
l3SavedQuery: open SQL editor, preview 200, delete saved query
```

## EditorArea

Editor surface sets:

```text
virtualDatabase -> virtualDatabase.form -> form-details
l1Object -> l1Object.editorSet
  default: l1Object.fieldsTable -> table
  variants: l1Object.fieldsTable, l1Object.previewSql
vdbSchemaNamespace -> vdbSchemaNamespace.editorSet
  default: vdbSchemaNamespace.objectsTable -> table
  variants: vdbSchemaNamespace.objectsTable, vdbSchemaNamespace.graph, vdbSchemaNamespace.fieldsTable
l2Object -> l2Object.editorSet
  default: l2Object.fieldsTable -> table
  variants: l2Object.fieldsTable, l2Object.graph, l2Object.sql, l2Object.preview
l3SavedQuery -> l3SavedQuery.editorSet
  default: l3SavedQuery.sql -> code
  variants: l3SavedQuery.sql, l3SavedQuery.preview
```

Variant changes keep the same primary tree selection and replace both EditorArea content and SecondarySideBar content.

### virtualDatabase.form

Sections:

```text
name and description
L1 mapping summary
schema namespace summary for L2/L3
compile status
publish status
Avatica URL preview when published
```

Toolbar commands:

```text
Compile -> compileVirtualDatabase when EDIT/PUBLISH allowed
Publish -> publishVirtualDatabase when PUBLISH allowed
Clone -> cloneVirtualDatabase when CLONE allowed
Save state -> saveState when owner/admin
Restore state -> restoreState when relevant and owner/admin
```

L1 summary is marked `UI only`. Published Avatica URLs expose only compiled L2/L3 namespaces.

### l1Object.editorSet

Header:

```text
Claims L1 / CLAIMS
L1 mapping · source L0 object LDBFIX.SQL_CLAIM · not exposed in Avatica
```

Toolbar commands:

```text
[Save mapping]
[Preview 200]
[Discover ranges]
[Delete mapping]
```

`Preview 200` executes the L1 mapping with a fixed 200-row cap and writes results to Panel tab `Preview Results`.

`Discover ranges` is enabled only when at least one selected field is non-text. Text fields show disabled reason: `Text fields are not eligible for enum/range discovery.`

#### l1Object.fieldsTable

Purpose: field-level mapping for wide IBM i records without forcing graph work.

Filter row:

```text
Search field: [ MEMBER ]
Included: [All]
Type: [All]
Range status: [All]
```

Main columns:

```text
□
Source column
Exposed field
SQL-visible type
IBM i notation
Nullable
Key tuple
Included
Transform
Enum/range status
row menu
```

Example rows:

```text
□ CLM_ID       claim_id        DECIMAL(9,0)   (P 9,0)    no   PK(1)   yes  direct        ready       ⋯
□ MEMBER_ID    member_id       DECIMAL(9,0)   (P 9,0)    no   FK(1)   yes  direct        discovered  ⋯
□ PLAN_ID      plan_id         CHAR(4)        (A 4)      no   FK(2)   yes  direct        disabled    ⋯
□ FULLNM       full_name       VARCHAR(80)    (A 80)     yes  -       yes  trim(FULLNM)  disabled    ⋯
```

Editable cells:

```text
Exposed field
Included
Transform
```

SecondarySideBar for selected field:

```text
Field Inspector
Source column and SQL-visible type
IBM i notation, when available
Exposed field name
Included switch
Transform editor
Key tuple membership
Enum/range block for non-text fields
Commands: Preview 200, Discover range for selected field
```

### vdbSchemaNamespace.editorSet

Header:

```text
Schema namespace BILLING
Augmented schema · L2/L3 · exposed after publish
```

Variant switcher:

```text
Objects | Fields | Graph
```

Toolbar commands:

```text
[Create L2 object]
[Create L3 saved query]
[Preview selected 200]
[Compile]
[Publish]
```

#### vdbSchemaNamespace.objectsTable

Rows: L2 objects and L3 saved queries in the namespace.

Columns:

```text
□
Name
Layer
Kind
Inputs
Output fields
Published name
row menu
```

Example rows:

```text
□ CLAIMS_ENRICHED     L2  table/view  CLAIMS, MEMBERS       42  BILLING.CLAIMS_ENRICHED   ⋯
□ CLAIM_SUMMARY       L3  saved query  CLAIMS_ENRICHED       12  BILLING.CLAIM_SUMMARY     ⋯
```

#### vdbSchemaNamespace.fieldsTable

Purpose: dense field review across all L2/L3 objects in a namespace.

Controls:

```text
filter row
object filter
layer filter L2/L3
field search
type filter
column visibility
sort
open owning object
preview selected 200
```

#### vdbSchemaNamespace.graph

Purpose: presentation and relationship review across L2/L3 objects.

Graph controls:

```text
pan / zoom / fit
select object node
select join/relationship edge
layout / arrange
reveal selected object
preview selected 200
```

### l2Object.editorSet

Header:

```text
CLAIMS_ENRICHED
L2 object · namespace BILLING · exposed after publish
```

Variant switcher:

```text
Fields | Graph | SQL | Preview
```

#### l2Object.fieldsTable

Purpose: the default editor for 125-field records and augmented objects.

Columns:

```text
□
Output field
Input object
Input field/expression
SQL-visible type
IBM i notation when inherited
Nullable
Included
Transform/expression
row menu
```

Toolbar:

```text
[Add field]
[Delete selected]
[Preview 200]
[Open graph]
[Open SQL]
```

#### l2Object.graph

Purpose: join and projection authoring over L1/L2 inputs.

Controls:

```text
input object palette
join edge creation
cardinality picker
field projection handles
fit / layout
Preview 200
```

#### l2Object.sql

Purpose: SQL-backed authoring when the L2 object is defined by SQL instead of only field-table/graph edits.

Completion source: current L1/L2 model, published function packs, and namespace objects.

#### l2Object.preview

Reads the same fixed-cap preview result as the Panel, but the authoritative output location remains Panel tab `Preview Results`.

### l3SavedQuery.editorSet

Header:

```text
CLAIM_SUMMARY
L3 saved query · namespace BILLING · exposed after publish
```

Variant switcher:

```text
SQL | Preview
```

Code editor commands:

```text
[Save]
[Preview 200]
[Format SQL]
[Compile]
```

Completion source: L2/L3 objects in the current virtual database and published function packs. L1 objects are usable only through the authoring model where explicitly allowed; they are not emitted as Avatica schemas.

## Preview execution UI

`Preview 200` appears on L1 mapping, L2 object, L3 saved query, and namespace selection surfaces.

Rules:

- preview uses the active runtime connection selected in Connections activity;
- missing active runtime connection disables preview with reason `Connect to a profile first`;
- result cap is fixed at 200 rows;
- results appear in Panel tab `Preview Results`;
- preview does not publish and does not change saved model state;
- preview errors show an editor-top blocking issue banner and the backend message in Panel.

Panel tab layout:

```text
Preview Results
  Status line: Preview capped at 200 rows · 173 returned · 2026-05-19 20:14
  Table: row number + result columns
  Footer: SQL/rendered plan summary when available
```

## Field enum/range discovery UI

Field enum/range discovery is for L1 mappings only.

Rules:

- enabled only for non-text fields selected in `l1Object.fieldsTable`;
- disabled for CHAR/VARCHAR/CLOB-like text fields;
- uses the active runtime connection;
- writes results to Panel tab `Field Ranges`;
- does not duplicate field metadata in the relationship or mapping schema; it stores discovery output against the L1 field id.

Panel tab layout:

```text
Field Ranges
  Status line: Discovery complete · 3 fields · active profile PROD
  Table columns:
    Field
    SQL-visible type
    distinct count
    min
    max
    sample values
    scanned rows/limit
    last run
```

## SecondarySideBar

For code surface:

```text
selected issue/range -> blocking issue detail and target focus
selected identifier -> object/field details from current virtual database model
```

For graph surface:

```text
node -> object details and commands
edge -> join/relationship details and commands
background -> namespace summary
```

For table surface:

```text
row/cell -> field, mapping, object, or blocking issue details
```

For preview surface:

```text
selected result column -> field/expression details when traceable
selected result row -> row number and copy-row command
```

## Panel

Activity-contributed tabs are used for:

```text
Preview Results, capped at 200 rows
Field Ranges for L1 non-text fields
compile output
publish result
operation output when explicitly opened
handoff proposal review when applicable
```

## OverlayHost

Uses:

```text
OperationDialog for compileVirtualDatabase and publishVirtualDatabase
command payload forms for create L1 mapping, create schema namespace, create L2 object, create L3 saved query
confirm dialogs for destructive deletes
settings modal from shell
```

Preview and field range discovery do not use OverlayHost; their output goes to Panel.

## Loading/error states

```text
loading tree -> ExplorerPane skeleton
loading code/table/graph -> active surface loading state
missing active runtime connection -> preview and discovery commands disabled
compile failure -> OperationDialog terminal failure and editor-top blocking issue banner
publish failure -> OperationDialog terminal failure and editor-top blocking issue banner
preview failure -> editor-top blocking issue banner and Panel error output
range discovery failure -> editor-top blocking issue banner and Panel error output
selected object missing -> unsupported/empty state
```

## E2E selectors

```text
activity.virtualDatabases
virtualDatabases.new
virtualDatabases.explorer.vdb.{id}
virtualDatabases.explorer.l1Object.{id}
virtualDatabases.explorer.vdbSchemaNamespace.{id}
virtualDatabases.explorer.l2Object.{id}
virtualDatabases.explorer.l3SavedQuery.{id}
virtualDatabase.compile
virtualDatabase.publish
l1Object.fieldsTable
l1Object.preview200
l1Object.discoverRanges
vdbSchemaNamespace.objectsTable
vdbSchemaNamespace.graph
vdbSchemaNamespace.fieldsTable
l2Object.fieldsTable
l2Object.graph
l2Object.sql
l2Object.preview200
l3SavedQuery.sql
l3SavedQuery.preview200
panel.previewResults
panel.fieldRanges
```

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-frame]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/LeumitDB/03-architecture/authoring-workbench]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.
- Virtual database authoring uses editor variants instead of extra ExplorerPane nodes for every internal concern.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Blocking backend failures appear in the owning editor-top banner or OperationDialog.
- Preview and field range failures appear in the owning editor-top banner and Panel output.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.
- E2E check: L1 preview returns at most 200 rows and does not expose L1 through Avatica.
- E2E check: text fields cannot start enum/range discovery.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-080`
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

- [ ] AC-IRT-080-001: Virtual Databases Activity Layout has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-080-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-080-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-080-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md` plus row `IRT-080` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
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

Task row: `IRT-080`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ui-bindings` | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements]] | requirements input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/schemas/editor-surface-binding.schema.json]] | schema input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.invalid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.valid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements]] | requirements input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-instance.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-session-state.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-change.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-envelope.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.invalid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.valid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/requirements]] | requirements input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/secondary-selection.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/surface-binding-manifest.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-command-bar-context-menu-drift.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-secondary-selection-retained.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-metadata-graph-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-sql-code-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-surface-bindings.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/executable-checks]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/requirements]] | requirements input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/schemas/ui-binding-manifest.schema.json]] | schema input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-missing-context-menu-command.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-secondary-binding-target.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/valid-ui-bindings.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/executable-checks]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-080-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-080-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-080-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-080-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-080-005 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |
| GF-IRT-080-006 | N/A | Direct dependency `LeumitDB/ui-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

| Field | Value |
|---|---|
| Component name | `VirtualDatabasesActivityLayout` |
| Component type | `page` / shell activity layout |
| Atomic Design level | page |
| Owner | LeumitDB |
| Status | draft; blocks implementation if this section drifts from code |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]], [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | No standalone browser route is required; reachable inside the authenticated LeumitDB workbench. |
| ActivityBar | `virtualDatabases.activity` labelled `Virtual Databases` with `database authoring icon`. |
| ExplorerPane | Activity explorer renders only the tree described below for this activity. |
| EditorArea | Renders declared surface bindings for the selected tree node: `virtualDatabase.form; l1Object.fieldsTable/previewSql; vdbSchemaNamespace objects/fields/graph; l2Object fields/graph/sql/preview; l3SavedQuery sql/preview`. |
| SecondarySideBar | Follows editor secondary selection and shows field, row, graph, code-range, operation, or empty guidance owned by the active surface. |
| Panel | Shows command output, validation summaries, preview/import/compile/restore logs, or empty state as declared by the activity. |
| OverlayHost/toast | Hosts OperationDialog, confirmation dialogs, command payload dialogs, and copy/success toasts declared below. |
| Session prerequisite | `GET /api/leumitdb/me` succeeds before this activity mounts. |
| Permissions | Role/ownership gates hide or disable restricted nodes and commands before dispatch. |
| Unauthenticated behavior | Login screen only; no activity tree or editor surface is mounted. |
| Unauthorized behavior | Forbidden EditorArea state or hidden activity/node with no destructive controls. |

### Wireframe

```text
┌ ActivityBar ┬ ExplorerPane: Virtual Databases ┬ EditorArea: selected surface ┬ SecondarySideBar ┐
│ Virtual Databases    │ My VDBs
│            │   virtualDatabase
│            │     L1 Mappings
│            │       l1Object
│            │     Augmented Schemas
│            │       vdbSchemaNamespace
│            │         l2Object
│            │         l3SavedQuery
│            │ Visible VDBs
│            │   virtualDatabase │ command bar + host body │ selected detail │
│            │ empty/loading/error    │ validation/status    │ or guidance     │
└────────────┴────────────────────────┴──────────────────────┴─────────────────┘
Panel: activity output and diagnostics; OverlayHost: blocking operations and confirmations
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| ActivityBar item | Activity entry | `Virtual Databases` / `database authoring icon` | visible, selected, hidden, disabled |
| Explorer header | Activity title and optional refresh/root command if declared in this file | `Virtual Databases` | loading, empty, failure |
| Explorer tree | Activity-specific grouping rows and domain nodes | node labels and icons from tree manifest | selected, expanded, collapsed, read-only, forbidden |
| Editor command bar | Commands for selected surface | labels from controls manifest | enabled, disabled with reason, pending |
| Editor host body | Form, table, graph, or code host resolved by surface binding | host title and field/table labels | loading, empty, dirty, valid, invalid, error |
| SecondarySideBar | Context detail for selected field/row/range/node | detail title and action labels | empty, selected, validation issue |
| Panel | Non-blocking output, preview, logs, diagnostics | tab labels from activity spec | empty, running, success, failure |
| OverlayHost | OperationDialog, confirmation, payload dialog | title and action labels from overlay manifest | open, blocked while running, terminal success, terminal error |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `virtualDatabases.activity.open` | Virtual Databases | activity button | database | ActivityBar | Activates VDB authoring activity. | Authenticated user. | Login required. | `virtualDatabases.layout.open` | Enter/Space | `data-testid="activity.virtualDatabases"` |
| `virtualDatabases.vdb.open` | Virtual database | tree row | database | ExplorerPane | Opens virtualDatabase form. | Visible VDB row exists. | No VDB selected. | `virtualDatabases.vdb.select` | Enter | `data-testid="virtualDatabases.vdb.open"` |
| `virtualDatabases.compile` | Compile | button | build | virtualDatabase toolbar | Compiles L2/L3 schema graph. | Owner/admin with valid VDB. | Read-only, invalid, or compile pending. | `compileVirtualDatabase` | Enter/Space | `data-testid="virtualDatabases.compile"` |
| `virtualDatabases.publish` | Publish | button | upload | virtualDatabase toolbar | Publishes compiled L2/L3 schemas to Avatica exposure. | Compile succeeded and user has publish permission. | No successful compile or no publish permission. | `publishVirtualDatabase` | Enter/Space | `data-testid="virtualDatabases.publish"` |
| `virtualDatabases.preview200` | Preview 200 | button | table | Object toolbar | Runs capped preview and writes Panel results. | Previewable L1/L2/L3 object selected. | No previewable object or operation pending. | `previewVirtualDatabaseObject200` | Enter/Space | `data-testid="virtualDatabases.preview200"` |
| `virtualDatabases.discoverRanges` | Discover ranges | button | search | L1/L2 field toolbar | Discovers enum/range values for selected non-text fields. | At least one non-text field selected. | Text fields are not eligible. | `discoverL1FieldRanges` | Enter/Space | `data-testid="virtualDatabases.discoverRanges"` |
| `virtualDatabases.saveState` | Save state | button | archive | virtualDatabase toolbar | Saves manual state snapshot. | Owner/admin and VDB selected. | Read-only or no VDB. | `saveState` | Enter/Space | `data-testid="virtualDatabases.saveState"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `virtualDatabases.layout.tree` | group | My VDBs, Visible VDBs, L1 Mappings, Augmented Schemas | folder | visibility and ownership grouping | group label | fixed group order | expand/collapse | No VDBs visible |
| `virtualDatabases.layout.tree` | virtualDatabase | Virtual database name | database | vdb id/name/owner/status | name plus compile/publish status in editor | owner group then name | select opens form | No virtual databases |
| `virtualDatabases.layout.tree` | l1Object | L1 mapping | table/view | l1 id/source/display name | source icon plus display name | inside L1 group | select opens fieldsTable | No L1 mappings |
| `virtualDatabases.layout.tree` | vdbSchemaNamespace | Schema namespace | folder | namespace id/name | schema name | inside Augmented Schemas | select opens namespace editor set | No schema namespaces |
| `virtualDatabases.layout.tree` | l2Object | L2 object | table/view | object id/name/kind | kind icon plus name | inside namespace | select opens L2 editor set | No L2 objects |
| `virtualDatabases.layout.tree` | l3SavedQuery | L3 saved query | query | query id/name | query icon plus name | inside namespace | select opens SQL editor | No saved queries |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `virtualDatabases.compileOperation` | Compile button | Compiling virtual database | Progress log, validation summary, Close | Close after terminal result | Blocks duplicate compile | `compileVirtualDatabase` | N/A |
| `virtualDatabases.publishOperation` | Publish button | Publishing virtual database | Progress log, Avatica exposure result, Close | Close after terminal result | Blocks duplicate publish | `publishVirtualDatabase` | N/A |
| `virtualDatabases.previewPanel` | Preview 200 button | Preview Results | Panel tab with capped table result | Panel tab body | Panel close does not cancel completed preview | `previewVirtualDatabaseObject200` | N/A |
| `virtualDatabases.deleteConfirm` | Delete command | Delete VDB object | Cancel, Delete | Cancel | Escape/cancel closes | `deleteVirtualDatabase/deleteL1Mapping/deleteSchemaNamespace/deleteL2Object/deleteL3SavedQuery` | Delete selected VDB object. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `virtualDatabases.layout.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `virtualDatabases.layout.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `virtualDatabases.layout.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `virtualDatabases.layout.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `virtualDatabases.layout.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open VirtualDatabasesActivityLayout | `virtualDatabases.layout.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `VirtualDatabasesActivityLayoutViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh VirtualDatabasesActivityLayout | `virtualDatabases.layout.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `VirtualDatabasesActivityLayoutView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate VirtualDatabasesActivityLayout | `virtualDatabases.layout.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `VirtualDatabasesActivityLayoutCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `virtualDatabases.layout.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `VirtualDatabasesActivityLayoutCommandInput` | `VirtualDatabasesActivityLayoutCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `virtualDatabases.layout.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `VirtualDatabasesActivityLayoutViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | Applies to VDB validate/compile/publish flows: SHACL/Jena report mapping is required for semantic model validation; preview execution and Avatica URL failures remain backend runtime errors. |
| No-secret logging | yes | IBM i passwords, LeumitDB passwords, JDBC password values, session identifiers, and CSRF tokens are never rendered in Panel, OperationDialog, logs, telemetry, or copy text. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Activity buttons use `aria-label`; trees use `role="tree"`; tables use `role="table"` or semantic table; alerts use `role="alert"`; dialogs use labelled dialog primitives. |
| Keyboard navigation | Tab order follows ActivityBar, ExplorerPane, EditorArea command bar, primary host content, SecondarySideBar, Panel, and OverlayHost when present. |
| Focus order/restore | Opening a surface moves focus to the surface heading or first enabled control; closing overlays restores focus to the trigger. |
| Screen reader text | Icon-only controls expose labels and disabled reasons; status changes use polite live regions except blocking errors. |
| Contrast/tokens | Uses SemanticShell theme tokens from [[ApplicationShell/SemanticShell/05-frontend/theme-system]] and LeumitDB theme usage from [[ApplicationShell/LeumitDB/05-frontend/theme-usage]]. |
| Reduced motion | Loading, progress, graph pan, and overlay transitions honor reduced-motion settings by removing non-essential animation. |
| Disabled explanation | Disabled controls expose reason text in tooltip, inline help, or adjacent validation summary. |

### Design tokens and styling

| Styling area | Specification |
|---|---|
| Spacing | Shell density tokens: compact tree rows, standard form gaps, command-bar spacing, Panel padding. |
| Typography | Shell title, section label, table header, body text, monospace code/JDBC URL tokens. |
| Color | Theme foreground/background, selected, hover, focus, warning, destructive, success, and muted tokens only. |
| Border/radius/elevation | Shell panel border, surface card radius, overlay elevation, focus ring tokens. |
| Icon size | Activity and tree icons use shell icon sizing; row action icons remain compact and labelled. |
| Density | Activity trees use compact density; authoring tables use dense table rows; forms use standard density. |
| States | Hover, focus-visible, selected, read-only, dirty, loading, error, forbidden, and empty states must be tokenized. |
| Responsive behavior | Narrow layouts preserve ActivityBar and stack or collapse sidebars according to SemanticShell pane rules. |
| Primitive source | SemanticShell UI primitive wrappers; no direct product-local raw primitive import unless a packet explicitly authorizes it. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated files manifest | See `## Required generated files manifest — 2026-05-20` in this note | Generated target, source manifest, and consuming packet must update together. |
| UI binding contract | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | Control ids, command placement, labels, and selectors change together. |
| Surface binding contract | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | Surface ids, host kind, secondary selection, and command context change together. |
| SemanticShell host rules | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | Host props, state ownership, and validation display change together. |

### Acceptance criteria

- [ ] Component is reachable exactly through the specified shell entry and no detached shell frame is introduced.
- [ ] Every control in the controls manifest exists with matching label, icon, enabled state, disabled reason, command/API, keyboard path, and selector.
- [ ] Every table, tree, or list node/column in the manifest exists and uses the declared source fields and selection behavior.
- [ ] Every dialog, menu, popover, OperationDialog, and destructive confirmation follows the overlay manifest.
- [ ] Loading, empty, success, disabled, forbidden, stale, and error states render in the declared shell region.
- [ ] Commands and APIs match the command/API map and do not use undeclared endpoints or local-only shortcuts for backend changes.
- [ ] Validation and security rules block unsafe actions and display safe messages without secrets.
- [ ] Accessibility rules pass component-level keyboard, focus, ARIA, and screen-reader review.
- [ ] Generated-file and dependency impacts are updated when upstream contracts change.
- [ ] Visual layout matches the wireframe and design-system requirements.

### Verification steps

1. Inspect the rendered shell surface against the wireframe, anatomy, and controls manifest.
2. Run `python3 ApplicationShell/tools/validate-ui-component-specs.py --max-errors 200`.
3. Run contract/generated-file validators required by the implementation packet.
4. Verify success and failure paths for every command/API listed above with declared fixtures.
5. Record pass/fail evidence in the packet `verification.md` and incidents in `telemetry.md`.
