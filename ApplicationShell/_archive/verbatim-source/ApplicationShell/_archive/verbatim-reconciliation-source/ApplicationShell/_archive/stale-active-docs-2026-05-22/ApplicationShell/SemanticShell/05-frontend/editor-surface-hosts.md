---
id: editor-surface-hosts
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-lint.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-autocomplete.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-language-support.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-state-view-core.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md
  - ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide.md
testingDeps:
  - shell UI primitives implemented
  - surface host registry implemented
  - built-in surface hosts implemented
---

# Editor Surface Hosts

Editor surface hosts are reusable React components owned by SemanticShell.

They render contribution-provided models and emit typed changes, secondary selections, or command requests.

## Shared host responsibilities

Every host implements:

- loading state
- empty state
- error state
- dirty state
- save/apply/discard affordances when needed
- validation markers
- command placement
- primary selection awareness
- secondary selection output
- theme CSS variables
- keyboard focus rules

## Host registry

```ts
type SurfaceHostRegistry = {
  register(kind: EditorSurfaceKind, host: SurfaceHostDefinition): void
  get(kind: EditorSurfaceKind): SurfaceHostDefinition
}

type SurfaceHostDefinition = {
  kind: EditorSurfaceKind
  component: React.ComponentType<SurfaceHostProps>
}
```

## Form details host

Use JSON Forms-style schema rendering with shell-owned shadcn controls.

Contribution provides schema, UI schema, data, read-only flag, and field-level commands if needed.

## Table host

Use TanStack Table for row/column state.

Contribution provides columns, rows, row id, editability, row commands, and cell render adapters when needed.

## Code host

Use CodeMirror 6 through [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract|code-editor-surface-contract]].

SemanticShell owns:

- `EditorView` lifecycle;
- document text bridge;
- dirty/read-only state;
- language registry;
- completion provider registry;
- issue provider registry;
- command dispatch;
- code-range secondary selection;
- editor-top blocking issue banner routing.

Contributions provide:

- language id;
- document id and text paths;
- completion provider id;
- issue provider id;
- command ids;
- backend APIs used by providers.

SQL and Java use the same Code host. Product code must not create a separate CodeMirror host.

## Contribution-based CodeMirror host update — 2026-05-20

The code host now resolves through the generic SemanticShell CodeMirror contribution platform. Generic lifecycle, profile/module registration, no-op providers, bidi policy, protected ranges, completion, diagnostics, hover, and theme concerns remain in SemanticShell frontend core. Concrete SQL, Calcite, Java, Gauge, normalized HTML, DSL/Lezer, repo-source, and collaboration behavior is contributed by optional modules.

Backend integration is through SemanticShell backend packs that client backends copy or adapt; product code must not bypass the provider contract from the core editor host.

## Graph host

Use React Flow.

Contribution provides graph projection, session state, modes, node/edge presentation, selection forms, connection rules, arrange behavior, and optional node/edge render adapters.

The graph host is generic. Product-specific graph behavior enters only through the graph surface contribution.

## Package choices

Initial implementation packages:

- React
- TypeScript
- shadcn/ui primitives over Radix where suitable
- Tailwind CSS and CSS variables for themes
- React Flow for graph
- CodeMirror 6 for code
- TanStack Table for tables
- JSON Forms pattern for forms
- Zustand or equivalent small store for shell runtime state
- ELK or a worker-backed layout function for graph auto-arrange when the product needs it

## Purpose

Define the concrete frontend host components that render registered editor surfaces and bridge them to shell state, commands, validation, secondary selection, Panel, and OverlayHost.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Backend/validation failures remain visible in the owning surface, Panel, or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation details

- Hosts are reusable React components owned by SemanticShell.
- Host props carry `SurfaceContext`, the loaded surface model, command dispatcher, validation issues, and secondary-selection callback.
- Hosts render shell UI primitives only. Contribution adapters receive constrained props and callbacks.
- Host loading/error/empty states are common, with host-specific content inside the primary editor area.

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx` | Common loading/error/empty/dirty frame around hosts | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts` | Host registration | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx` | Active binding resolver | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx` | Form/details host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx` | Table host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeEditorHost.tsx` | CodeMirror host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeLanguageRegistry.ts` | language id to extension factory registry | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CompletionProviderRegistry.ts` | contribution completion provider lookup | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/IssueProviderRegistry.ts` | contribution issue/lint provider lookup | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx` | Shell-owned greenfield graph seam; React Flow runtime adapter remains successor scope | partial |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide]] | combined implementation guide for built-in hosts | curated |
| [[ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture]] | CodeMirror setup and language service patterns | curated |
| [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]] | shell primitive wrapper model | curated |
| [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow]] | React Flow host API seam | curated |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout]] | graph layout/area arrange reference | curated |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection]] | graph secondary selection reference | curated |

## Graph host greenfield note — 2026-05-20

The active implementation is a shell-owned graph seam, not a direct Graphtool import. It renders contract metadata, nodes, areas, handles, edges, commands, disabled reasons, and declared gesture mappings. React Flow remains behind a future SemanticShell runtime adapter boundary. See [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]].

## Related specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]

## Code examples

```tsx
type SurfaceHostDefinition = {
  kind: EditorSurfaceKind
  component: React.ComponentType<SurfaceHostProps>
}

export function registerBuiltInSurfaceHosts(registry: SurfaceHostRegistry) {
  registry.register('form-details', { kind: 'form-details', component: FormDetailsSurfaceHost })
  registry.register('table', { kind: 'table', component: TableSurfaceHost })
  registry.register('code', { kind: 'code', component: CodeSurfaceHost })
  registry.register('graph', { kind: 'graph', component: GraphSurfaceHost })
}
```

## Testing details

| Check | Type | Requires |
|---|---|---|
| each built-in host registers once | unit | SurfaceHostRegistry |
| each host renders loading/error/empty | component | host components |
| host command button dispatches declared command id | component | command dispatcher test double |
| host emits secondary selection | component | shell store bridge |

## Open decisions

- Exact frontend package root is provisional while `ApplicationShell/frontend` is empty.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-245`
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

- [ ] AC-IRT-245-001: Editor Surface Hosts has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-245-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-245-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-245-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md` plus row `IRT-245` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-245`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/code-editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/ui-binding-contract` | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/node-selection-contract` | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements]] | requirements input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]] | schema input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/executable-checks]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements]] | requirements input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/schemas/ui-binding.schema.json]] | schema input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.invalid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.valid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/traceability-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/requirements]] | requirements input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/schemas/node-class.schema.json]] | schema input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/schemas/selection-envelope.schema.json]] | schema input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/node-class.invalid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/node-class.valid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/selection-envelope.invalid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/selection-envelope.valid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/contract-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/traceability-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-245-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-007 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-008 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-009 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-245-010 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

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
| Component name | Editor Surface Hosts |
| Component type | editor |
| Atomic Design level | organism |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]], [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local hosts mounted by `EditorArea`. |
| ActivityBar | N/A: selected activity determines active editor binding. |
| ExplorerPane | Selecting a node can activate a surface binding. |
| EditorArea | Renders `SurfaceHostShell` and host kind `form-details`, `table`, `code`, or `graph`. |
| SecondarySideBar | Receives secondary selections from host rows, fields, ranges, nodes, or edges. |
| Panel | Receives validation, diagnostics, command output, logs, or results routed by command runtime. |
| OverlayHost/toast | Blocking work uses `OperationDialog`; non-blocking completion may use toast or Panel. |
| Session prerequisite | Inherited from host product. |
| Permissions | Contribution visibility and command enabled state determine available hosts/actions. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Render hidden, disabled, forbidden, or unsupported shell state without mounting product internals. |

### Wireframe

```text
EditorArea
┌────────────────────────────────────────────────────────────┐
│ SurfaceHostShell header: title, dirty badge, CommandBar     │
│ optional issue banner or unsupported state                  │
├────────────────────────────────────────────────────────────┤
│ Host body scroll/canvas: form | table | CodeMirror | graph  │
├────────────────────────────────────────────────────────────┤
│ selection bridge -> SecondarySideBar; output -> Panel       │
└────────────────────────────────────────────────────────────┘
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Host header | Surface title, kind, dirty/read-only/status badge, commands | Save, discard, declared command labels/icons | loading, dirty, read-only, disabled, forbidden |
| Issue banner | Blocking validation or execution issue summary | Alert icon plus issue text | hidden, warning, error |
| Host body | Form fields, table grid, CodeMirror editor, or React Flow canvas | Host-specific labels from surface model | loading, empty, success, error, unsupported |
| Selection affordance | selected row/range/node/field | visible selection styling | selected, focused, stale |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.surface.command | Declared command | button/icon button | declared icon or none | Host header CommandBar | Dispatches declared UI binding command. | Command visible and enabled. | Disabled command reason from command state. | UI binding command id to command runtime. | Tab to command, Enter/Space activates. | `data-testid="shell.command.button"` plus `data-command-id`; icon-only button has `aria-label`. |
| shell.surface.save | Save or Apply | button | Save when declared | Host header | Persists valid dirty host draft. | Host dirty, writable, and valid. | Read-only, invalid, loading, or forbidden. | Declared save/apply command. | Enter/Space on focused button. | command button selector plus disabled description. |
| shell.surface.discard | Discard | button | X or none | Host header | Discards local draft or requests confirmation. | Host has local draft. | No dirty state or command forbidden. | Declared discard command or local discard event. | Enter/Space, Escape closes confirmation. | command button selector; confirmation uses OverlayHost. |
| shell.surface.issueBanner | Issue banner | alert | AlertTriangle | Above host body | Announces blocking validation or load issue. | Issue exists. | N/A display state. | Validation or issue provider result. | Focusable jump target when host supports it. | `data-testid="shell.surface.issueBanner"`, `role="alert"` for blocking errors. |
| shell.surface.body | Surface body | editor/graph/table/form region | none | Host body | Hosts editing and selection. | Surface model loaded. | Loading, empty, error, or unsupported. | Host-specific change/select callback. | Host-specific, with escape path to header. | `data-testid="shell.surface.body"`, `data-surface-id`. |
| shell.surface.loading | Loading | status | none | Host body | Shows pending load. | Load pending. | N/A display state. | Server state cache load. | N/A | `data-testid="shell.surface.loading"`, `aria-live="polite"`. |
| shell.surface.empty | Empty | empty state | none | Host body | Shows no editable content. | Loaded model is empty. | N/A display state. | N/A display state. | N/A | `data-testid="shell.surface.empty"`. |
| shell.surface.error | Error | alert | AlertTriangle | Host body or Panel link | Shows failed load or command. | Failure exists. | N/A display state. | Failed command/API result. | Focusable alert. | `data-testid="shell.surface.error"`, `role="alert"`. |
| shell.surface.unsupported | Unsupported | empty state | none | Host body | Shows missing or unsupported host kind. | Registry lookup fails. | N/A display state. | N/A display state. | N/A | `data-testid="shell.surface.unsupported"`. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| table-surface-host | row/cell | Contribution column labels | declared column icon or none | contribution rows and column value paths | column formatter adapter when declared | TanStack Table state as declared by contribution | compact rows 28px, regular rows 32px | row/cell selection may publish secondary selection | `shell.surface.empty` when no rows. |
| graph-surface-host | node/edge | Node/edge presentation labels | declared node/edge icon or none | graph projection nodes/edges | graph adapter formatting | graph filtering only when declared by surface model | React Flow viewport fills host body | node/edge selection publishes secondary selection | empty graph state when no nodes/edges. |
| form-details-host | N/A | N/A | none | schema/data fields | field formatter from schema | N/A | form field compact 32px, regular 36px | field focus and edit | empty schema state. |
| code-host | N/A | N/A | none | document text | CodeMirror language support | N/A | editor font size from theme | text/range selection | empty document state. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| surface-context-menu | right click or keyboard menu on declared target | Declared command menu | UI binding menu items | first enabled menu item | Escape or outside click closes | Declared command ids | N/A unless a destructive command supplies confirmation. |
| surface-discard-confirm | Discard dirty draft when confirmation is declared | Discard changes | Cancel and Discard | Cancel | Escape/Cancel closes and restores focus | discard command or local discard event | Destructive copy must name the affected surface. |
| surface-operation-dialog | Blocking command starts | Operation title from command | progress, logs, terminal actions | dialog title or first enabled action | Close only when policy allows | operation overlay contract | N/A unless destructive operation requires confirmation. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Active surface binding and kind | shell store | Explorer/activity selection | selection or activity change | session/layout state | shell integration test. |
| Loaded surface model | server state cache | surface load | refresh/apply/discard result | invalidated by backend result or explicit refresh | host load test. |
| Dirty/read-only/error/loading flags | host shell derived state | loaded model and command state | host edits and command results | derived, not saved directly | component state tests. |
| Draft edits | host component or third-party runtime | loaded model | form/table/code/graph input | saved only through declared command | host edit tests. |
| CodeMirror EditorState/View | Code host third-party runtime | document text and language registry | editor transactions | disposed on host unmount | Code host tests. |
| React Flow viewport/nodes/edges | Graph host third-party runtime | graph projection and session state | graph interactions | session state when declared | graph host tests. |
| Secondary selection | shell store | no selection | host selection callback | reset on surface/activity change | selection tests. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Resolve host | local registry lookup | `EditorSurfaceHost.resolve` | local UI-only | active binding | `SurfaceHostDefinition` | Correct host renders. | Unsupported state renders without crash. |
| Edit value | host change event | host-specific handler | local UI-only until command | host draft patch | host draft state | Dirty state and validation update. | Inline error or rejected edit state. |
| Dispatch command | UI binding command id | `CommandDispatcher.dispatch` | SemanticShell command runtime or typed backend API | declared command input | declared command result | Affected surfaces, Panel, or overlay update. | Previous data retained and error visible. |
| Publish secondary selection | row/range/node/field selection | host selection bridge | local UI-only | selection payload | shell selection state | SecondarySideBar updates. | Empty guidance when selection invalid. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Validate surface model, UI bindings, draft state, and disabled reasons before dispatch. |
| Backend validation | yes | Command runtime validates command inputs and returns typed issues. |
| Product-rule validation | yes | Product rules enter only through contracts and provider ids. |
| Permission/security | yes | Contribution visibility and command enabled state gate rendering and dispatch. |
| CSRF/session | yes | Browser requests inherit host product session and same-origin CSRF policy. |
| SHACL/Jena | no | N/A: generic hosts display validation issues but do not own semantic shape evaluation. |
| No-secret logging | yes | Host errors and operation logs must redact credentials and secrets. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Header commands are buttons; issue banner uses alert semantics for blocking errors; host body has labelled region. |
| Keyboard navigation | Tab order is header commands, issue banner jump target, host body, then secondary/panel controls. |
| Focus order/restore | Overlay confirmations restore focus to triggering command. |
| Screen reader text | Badges include text for dirty, read-only, loading, error, and unsupported. |
| Contrast/tokens | Uses shell contrast and focus-ring variables. |
| Reduced motion | Host transitions and graph animations respect reduced motion. |
| Disabled explanation | Disabled commands expose visible or accessible reason. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | Toolbar and body spacing from workbench compact/regular density. |
| Typography | UI font from theme; code font from editor font setting. |
| Color | Shell variables from style-system only. |
| Border/radius/elevation | Shell surface border, radius, and focus ring. |
| Icon size | Toolbar icons use shell primitive icon size. |
| Density | Table rows 28px compact/32px regular; form fields 32px/36px. |
| States | Loading, empty, error, dirty, read-only, selected, hover, focus, forbidden, unsupported. |
| Responsive behavior | Host body flexes in EditorArea min 480px; scroll owner is host body. |
| Primitive source | SemanticShell primitive wrappers; CodeMirror, React Flow, TanStack Table, and JSON Forms pattern remain behind host seams. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Contract target changes require updating host generated-consumer boundaries. |
| Editor surface contracts | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | Schema or event changes require host props and tests to change. |
| UI binding and selection | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]], [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | Command, selector, or selection changes update controls and state tests. |
| Consuming components | [[ApplicationShell/SemanticShell/05-frontend/components/editor-area]], [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar]], [[ApplicationShell/SemanticShell/05-frontend/components/panel]], [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] | Region behavior must stay aligned with hosts. |

### Acceptance criteria

- [ ] Each built-in host kind renders loading, empty, success, dirty, read-only, validation-error, command-error, forbidden, and unsupported states.
- [ ] Controls, table/tree/list, and overlay manifests use standard headers and concrete selector/command mappings.
- [ ] Table, graph, code, and form host state remains behind SemanticShell host seams.
- [ ] Missing host registration renders unsupported state without corrupting saved data.
- [ ] No product code bypasses shell host ownership or primitive wrappers.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run host component tests for `SurfaceHostShell`, `EditorSurfaceHost`, `FormDetailsSurfaceHost`, `TableSurfaceHost`, `CodeEditorHost`, and `GraphSurfaceHost`.
