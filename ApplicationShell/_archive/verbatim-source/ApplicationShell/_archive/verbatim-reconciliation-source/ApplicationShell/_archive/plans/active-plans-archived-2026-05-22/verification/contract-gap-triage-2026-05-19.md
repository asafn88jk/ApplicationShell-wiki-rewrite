---
id: contract-gap-triage-2026-05-19
status: draft
kind: verification
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/plans/appshell-readiness-cold-exec-graduation-2026-05-19.md
  - ApplicationShell/spec-system.md
testingDeps: []
---

# Contract Gap Triage Matrix — 2026-05-19

Scope: every current `open-gaps.md` item under `ApplicationShell/LeumitDB/04-contracts` and `ApplicationShell/SemanticShell/04-contracts`.

Severity key:

- `P0`: blocks cold execution.
- `P1`: blocks full E2E.
- `P2`: naming, tooling, copy, or polish cleanup.
- `Accepted`: tracked as a non-blocking deferral in the current pack.

No gaps are closed by this matrix.


## Gap Closure Update — 2026-05-19

After [[ApplicationShell/plans/contract-gap-closure-cold-ready-plan-2026-05-19]], readiness report counts 0 active open gap items across contract packs. The defaults approved in that plan are recorded in each affected `spec.md` under `Gap Closure Decisions — 2026-05-19`.

Execution packets are not automatically marked ready. Rows 2-9 in [[ApplicationShell/execution-packets/README]] are now `planned`: contract gaps are closed, but concrete packet folders, owned files, commands, fixtures, and acceptance checks still need projection.

## Contract Hardening Update — 2026-05-19

Readiness report after [[ApplicationShell/plans/contract-pack-hardening-executable-tests-2026-05-19]] still counts 83 open gap items across 29 packs. Each open-gap bullet now includes owner, impact, and unblock text. No gap was removed unless supporting artifacts were changed.

Executable-check coverage is now 32/32 contract packs. Non-strict artifact findings are reduced from 15 to 2 and disposition is recorded in [[ApplicationShell/plans/verification/non-strict-artifact-disposition-2026-05-19]].

## Wave 2 update — 2026-05-19

Readiness report now counts 83 open gap items. Lane F closed the earlier P0 blockers for password hashing, frontend session mechanism, bootstrap admin, IBM i password encryption envelope, active runtime profile session storage, per-user profile lookup, and URL-with-password sample wording.

Current P0 blockers still preventing broad cold execution:

- Commands: per-command payload DTO schemas and preview/apply behavior remain open in [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md|LeumitDB command contracts]] and [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps.md|LeumitDB commands]].
- Saved states: storage/content/restore rules remain open in [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md|LeumitDB saved states]] and [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/open-gaps.md|SemanticShell saved state]].
- Runtime operations: operation event transport/routing remains open in [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|LeumitDB operation overlays]] and [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md|LeumitDB state/events]].
- Validation and relationships: validation rule IDs, SHACL target mapping, proposal payloads, L0 relationship DDL, and type compatibility remain open in [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps.md|validation issues]] and [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md|L0 relationships]].
- State core: patch semantics in [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/open-gaps.md|SemanticShell state management]] and command-kind placement in [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/open-gaps.md|SemanticShell command validation]] remain open.

Older matrix rows below are retained as audit detail. If a row conflicts with this update, this update reflects the current state after Lane F.

## P0 blockers by slice

- Commands: missing per-command payload/DTO schemas and preview/apply behavior in [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md|LeumitDB command contracts]] and [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps.md|LeumitDB commands]].
- Auth and active connection: frontend session transport, user session mechanics, bootstrap admin, active runtime connection storage, and current-active endpoint alignment across [[ApplicationShell/LeumitDB/04-contracts/frontend-api/open-gaps.md|frontend API]], [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md|users]], and [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|IBM i connection profiles]].
- Persistence-heavy packs: saved-state storage/content/restore rules in [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md|LeumitDB saved states]] and [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/open-gaps.md|SemanticShell saved state]].
- Runtime operations: operation event transport/routing in [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|LeumitDB operation overlays]] and [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md|LeumitDB state/events]].
- Validation and relationships: stable validation rule IDs, SHACL target mapping, proposal payloads, L0 UUID/DDL/type rules in [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps.md|validation issues]] and [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md|L0 relationships]].
- State core: patch semantics in [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/open-gaps.md|SemanticShell state management]] and command-kind placement in [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/open-gaps.md|SemanticShell command validation]].

## LeumitDB matrix

| Pack | Item | Class | Unblock condition |
|---|---|---:|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/open-gaps.md|avatica-url-contract]] | Credential precedence between URL and `Properties` | Accepted | Driver adapter records the deterministic precedence it uses. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/open-gaps.md|avatica-url-contract]] | Escaping/encoding unusual virtual DB IDs or profile names | P1 | Define accepted character set plus encoding, or constrain IDs/names to simple tokens. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/open-gaps.md|avatica-url-contract]] | Error code strings for rejected Avatica connections | P1 | Backend error-contract work names the codes used by rejected Avatica connections. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/open-gaps.md|avatica-user-connection]] | Packaged client helper module path | P2 | Build/client packet picks the module path and examples reference it. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/open-gaps.md|avatica-user-connection]] | Avatica dependency version | P1 | Backend/client build files pin the Avatica version used by examples and tests. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/open-gaps.md|avatica-user-connection]] | JDBC client UX for copying sample password values | P2 | Frontend management screen specifies whether/how sample values can be copied. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md|command-contracts]] | Payload schemas per command are missing | P0 | Every command has a schema or explicit no-payload marker. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md|command-contracts]] | Preview/apply behavior per command incomplete | P0 | Each command declares preview/apply/discard support and validation outcomes. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md|command-contracts]] | `changedFrontendResources` names need Lane E query-key alignment | P1 | Frontend API query keys and changed-resource names are reconciled. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps.md|commands]] | Command-specific payload DTO fields missing | P0 | Backend DTO field lists are declared and traced to command schemas. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps.md|commands]] | Backend handler class names and generated frontend type file names missing | P2 | Implementation packet names handlers and generated files. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/open-gaps.md|commands]] | Per-command preview/apply support partially specified | P0 | Every backend-changing command declares whether preview is supported and how apply behaves. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/open-gaps.md|frontend-api]] | Exact schemas for status, virtual DBs, object surfaces, commands, proposals, saved states | P0 | Referenced packs expose concrete endpoint schemas or this API pack links to them explicitly. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/open-gaps.md|frontend-api]] | Authenticated frontend session transport | P0 | Login/session contract chooses cookie/header/token transport and required request behavior. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/open-gaps.md|frontend-api]] | Current-active connection endpoint alignment | P0 | Backend and UI agree whether current-active is a distinct endpoint or derived from profile list state. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/open-gaps.md|handoffs]] | External evidence artifact ingestion shape | P1 | Provider gateway packet declares artifact ingestion shape and limits. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/open-gaps.md|handoffs]] | Review surface diff rendering details | P1 | Frontend UX defines diff model and rendering expectations. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/open-gaps.md|handoffs]] | Operation retention and cancellation cleanup policy | P1 | Backend operations packet defines retention windows and cancel cleanup behavior. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|ibmi-connection-profiles]] | Active runtime connection session storage | P0 | Backend packet specifies how the current user's active connection is stored and cleared. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|ibmi-connection-profiles]] | Password encryption provider, key rotation, ciphertext format | P0 | Persistence/security packet defines encryption provider, rotation plan, and stored format. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|ibmi-connection-profiles]] | JT400 JDBC property names and timeout defaults | P0 | Backend connection packet lists exact JT400 properties and timeout defaults. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|ibmi-connection-profiles]] | Frontend login session cookie/header name | P0 | Shared API/session contract names the cookie/header and request handling rules. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md|ibmi-connection-profiles]] | Current-active endpoint vs profile-list cache | P0 | Backend and frontend choose one current-active read model and update both packs. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md|l0-relationships]] | UUID generation policy | P0 | Relationship contract defines UUID version/namespace/timing or defers to a named DB default. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md|l0-relationships]] | SQL DDL for global L0 relationships | P0 | Persistence packet adds concrete DDL and migration/test fixture references. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md|l0-relationships]] | IBM i/Db2 type compatibility table | P0 | Metadata/type-mapping contract publishes the compatibility table used by relationship validation. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/open-gaps.md|node-classes]] | Final icon identifiers by node kind | P2 | Theme/icon registry names each icon ID. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/open-gaps.md|node-classes]] | Persisted ID formats for imported objects, relationship sets, saved states | P1 | Persistence packs define ID formats and any migration rules. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/open-gaps.md|node-classes]] | Activity tree sort order and drag/drop policy | P1 | Frontend implementation confirms sort and drag/drop behavior in tests or UI contract. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|operation-overlays]] | Operation event transport mechanism | P0 | Runtime/API packet selects event delivery and reconnect behavior. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|operation-overlays]] | Cancellation behavior and cancel action | P1 | Operations contract either adds cancel action semantics or marks cancel unsupported for this slice. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|operation-overlays]] | Phase labels for JT400/JDBC, metadata import, compile, publish | P1 | Operation definitions enumerate stable phases and visible labels. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/open-gaps.md|operation-overlays]] | Backend exception-to-user-message mapping | P1 | Backend error contract maps exceptions to user-facing message keys. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/open-gaps.md|provider-input-output]] | Provider capability names | P1 | Provider gateway implementation declares capability names consumed by this pack. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/open-gaps.md|provider-input-output]] | Maximum context snapshot size and artifact retention | P1 | Backend operations limits define size caps and retention policy. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/open-gaps.md|provider-input-output]] | Proposal diff path grammar | P1 | Persistence schemas finalize path grammar or this pack narrows allowed paths. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md|saved-states]] | Saved-state storage engine, table/file names, export format | P0 | Persistence packet declares storage engine, names, and export format. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md|saved-states]] | Included entity field lists for authoring data categories | P0 | Saved-state contract lists fields included for each category. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md|saved-states]] | Retention, naming collision, restore conflict policies | P0 | Contract specifies retention, duplicate-name handling, and restore conflict outcomes. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md|state-and-events]] | Frontend query client library and generated key helper names | P2 | Frontend tooling packet chooses query client and generated helper filenames. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md|state-and-events]] | Event transport and operation-event routing | P0 | Runtime/API packet defines event transport and route from backend operations to UI updates. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md|state-and-events]] | Secondary selection schemas for graph/table/code selections | P1 | Surface contracts publish concrete secondary-selection schemas. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/open-gaps.md|surface-bindings]] | React host component names | P2 | SemanticShell implementation pack names host components. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/open-gaps.md|surface-bindings]] | Field-level schemas for each surface model | P1 | Backend/frontend model agreement publishes field-level model schemas. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/open-gaps.md|surface-bindings]] | Graph layout persistence keys | P1 | Saved-state contract defines graph layout keys consumed by surfaces. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/open-gaps.md|ui-bindings]] | Visual labels, icons, shortcuts, E2E test IDs | P2 | Frontend implementation naming packet finalizes labels, icons, shortcuts, and IDs. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/open-gaps.md|ui-bindings]] | Dedicated management status refresh command | P1 | UI/command contracts either add refresh command or document refresh via existing status query. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/open-gaps.md|ui-bindings]] | Delete confirmation copy | P2 | Product UX content review supplies final copy. |
| [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md|users]] | Password hashing algorithm, work factor, migration policy | P0 | User/security contract selects hashing algorithm, parameters, and migration behavior. |
| [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md|users]] | Frontend login/logout session mechanism | P0 | Session contract defines login/logout transport, persistence, and expiry behavior. |
| [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md|users]] | Bootstrap/seed admin user creation | P0 | Deployment/bootstrap packet defines how the first admin user is created and verified. |
| [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md|users]] | HTTP status and error code strings | P1 | Backend error contract finalizes status/code mapping for user API errors. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps.md|validation-issues]] | Stable validation rule IDs and SHACL file names | P0 | Validation pack names stable rule IDs and concrete SHACL files. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps.md|validation-issues]] | SHACL path to frontend target mapping table | P0 | Validation/UI contract adds a mapping table for every SHACL path. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps.md|validation-issues]] | Proposal payload shape for issues with `proposalId` | P0 | Proposal/handoff packs define payload shape and link it from validation issues. |

## SemanticShell matrix

| Pack | Item | Class | Unblock condition |
|---|---|---:|---|
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/open-gaps.md|command-validation-contract]] | Placement of command kind (`preview`/`apply`) | P0 | Command validation contract decides whether kind lives on request, declaration metadata, or dispatcher metadata. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/open-gaps.md|command-validation-contract]] | Shapes for selection, payload, focus, panel owned by consumers | Accepted | Consuming contracts publish those shapes; this pack keeps only generic validation boundaries. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/open-gaps.md|editor-surface-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/open-gaps.md|editor-surface-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/open-gaps.md|event-bus-contract]] | Envelope timestamp runtime clock and ordering guarantees | P1 | Runtime contract defines clock behavior and whether event ordering is guaranteed. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/open-gaps.md|event-bus-contract]] | Product-prefixed event extension registration rules | P1 | Event bus contract adds extension registration rules for product event maps. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/open-gaps.md|graph-surface-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/open-gaps.md|graph-surface-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
| [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/open-gaps.md|handoff-proposal-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/open-gaps.md|handoff-proposal-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/open-gaps.md|node-selection-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/open-gaps.md|node-selection-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/open-gaps.md|operation-overlay-contract]] | Disabled-command conflict detection while operation runs | P1 | Operation overlay contract defines the conflict rule and disabled-command output. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/open-gaps.md|operation-overlay-contract]] | Schemas for `RefreshHint`, `SurfaceTarget`, `PanelResultModel` owned elsewhere | Accepted | Owning contracts publish those schemas; this pack keeps the route names only. |
| [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/open-gaps.md|saved-state-contract]] | Restorable saved data contents beyond id/title/createdAt/metadata | P0 | Saved-state contract defines full snapshot contents before full persistence implementation. |
| [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/open-gaps.md|saved-state-contract]] | Conditional `savedStateId` enforcement for restore/delete | P0 | Decide schema variants vs command-validation enforcement and update tests. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/open-gaps.md|state-management-contract]] | Patch application semantics | P0 | State management contract chooses shallow replacement, field merge, or JSON Patch. |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/open-gaps.md|state-management-contract]] | Concrete primary/secondary selection schemas owned outside pack | Accepted | Owning selection/surface contracts publish schemas; this pack remains generic. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/open-gaps.md|theme-contract]] | Generated-code command | P2 | Frontend tooling scaffold adds the command and links it from the theme pack. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/open-gaps.md|ui-binding-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/open-gaps.md|ui-binding-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/open-gaps.md|workbench-contribution-contract]] | JSON Schema runner and generated TypeScript layout | P2 | Frontend tooling packet selects runner and generated-file layout. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/open-gaps.md|workbench-contribution-contract]] | Cross-pack startup validation order | P1 | Startup contract records validation ordering and registry failure behavior. |
