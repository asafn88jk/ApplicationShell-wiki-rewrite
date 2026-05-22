---
id: applicationshell-spec-readiness-audit-2026-05-18
status: active
kind: quality
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/resource-standard-rollout.md
  - ApplicationShell/plans/contract-pack-standard-rollout.md
testingDeps: []
---

# ApplicationShell Spec Readiness Audit — 2026-05-18

## Purpose

Record what is strong enough to build from, what is still weak, and what must be closed before cold execution packets can be produced without guessing.

Scope:

- [[ApplicationShell/spec-system]]
- [[ApplicationShell/implementation-detail-map]]
- [[ApplicationShell/SemanticShell/README]]
- [[ApplicationShell/LeumitDB/README]]
- [[ApplicationShell/plans/resource-standard-rollout]]
- [[ApplicationShell/plans/contract-pack-standard-rollout]]

## Current status

The spec set is much stronger than the earlier stubs, but it is not cold-ready yet.

What is now usable:

- section structure is stable enough for readers;
- SemanticShell and LeumitDB are separated;
- LeumitDB activities have initial concrete layouts;
- curated resources are local and validated;
- 28 contract packs exist;
- validators catch structural drift.

What is still weak:

- many contract packs still carry open gaps;
- frontend root and concrete LeumitDB backend root are still empty;
- codegen is named as a need, but the actual toolchain is not chosen;
- schemas/examples/tests get only first-pass inferred validation once the artifact validator rollout completes; deeper semantic agreement remains unchecked;
- no-mock E2E fixtures are still missing;
- exact backend library leaves and runtime choices are still incomplete.

## Verification evidence

Commands run from vault root:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --max-errors 200
python3 ApplicationShell/tools/validate-contract-packs.py --max-errors 200
python3 ApplicationShell/tools/validate-contract-methodology.py --max-errors 200
python3 - <<'PY'
import json, pathlib
count = 0
for path in pathlib.Path('ApplicationShell').rglob('*.json'):
    json.loads(path.read_text())
    count += 1
print(f'JSON parsed: {count}')
PY
```

Observed result:

- resource standard: PASS, 279 notes checked;
- contract packs: PASS, 28 packs checked;
- contract methodology: PASS, 28 packs checked;
- JSON parse check: PASS, 159 files parsed.

Git hygiene:

- ApplicationShell changes are isolated;
- `.obsidian/community-plugins.json` remains outside this plan and should stay uncommitted unless the user asks for it.

## Structural counts

| Item | Count | Meaning |
|---|---:|---|
| ApplicationShell Markdown notes | 462 | total Markdown notes under current scope |
| Resource notes | 98 | curated resource notes under `resources/` folders |
| Contract packs | 28 | folders under `04-contracts/*/` with `spec.md` |
| Open gap files | 28 | every current contract pack still has one |
| JSON artifacts | 159 | parse cleanly |
| Codegen target manifests | 18 | target files named, generator not chosen |
| Contract requirements files | 28 | every current contract pack now has one |

Dependency metadata snapshot:

| Bundle | Notes checked | Empty `implementationDeps` | Empty `testingDeps` |
|---|---:|---:|---:|
| SemanticShell | 71 | 28 | 38 |
| LeumitDB | 110 | 66 | 79 |

Interpretation:

- empty deps are valid for high-level notes;
- empty deps on backend, frontend, and flow specs are now a weak point because the no-mock testing model needs concrete running dependencies.

## P0 blockers before cold execution packets

### P0.1 Implementation roots are not real yet

`ApplicationShell/frontend` is empty. `ApplicationShell/backend` is also empty, but it is not a generic ApplicationShell backend contract. In current scope, the backend implementation root should be derived from [[ApplicationShell/LeumitDB/06-backend/README]] and its module specs. Any reusable backend runtime pieces can be extracted later only after the LeumitDB backend makes them concrete.

Impact:

- implementation packets would still need to decide project shape;
- a generic platform backend cannot be scaffolded first without guessing;
- E2E checks cannot be run;
- codegen targets cannot be verified.

Next action:

- define the LeumitDB backend package root and build structure first;
- map SemanticShell backend concepts to LeumitDB concrete modules only where LeumitDB uses them;
- extract shared backend runtime contracts later only when repetition makes that useful.

### P0.2 Contract packs have the method gate and first-pass artifact semantic validation

The `ApplicationShell/SemanticShell/04-contracts/contract-kernel` method has now been imported at the first enforceable level: every current contract pack has `requirements.md`, `REQ-` / `AC-` / `TEST-` traceability, and a `spec.md` link to the requirement file. The local methodology validator passes.

The first-pass artifact semantic validator exists once [[ApplicationShell/plans/contract-artifact-semantic-validation-rollout]] completes. It is intentionally conservative: it checks provable schema reference and keyword-shape issues, inferred example/schema validation, OpenAPI references, command artifact references, and persistence DDL coarse scans. Unmapped examples remain non-strict findings instead of strict failures.

Methodological donor:

- `ApplicationShell/SemanticShell/04-contracts/contract-kernel` is the donor for bundle discipline, trace ids, and staged validation.
- ApplicationShell imports the method only. Old DTO assumptions are not imported, especially old connection-profile exclusions.

Deeper checks still remain explicit. The first-pass validator does not replace:

- a full JSON Schema engine for complete dialect validation;
- a full OpenAPI parser for complete OpenAPI semantics;
- codegen compile checks for generated TypeScript/Java bindings;
- backend DTO/handler agreement checks for command payloads, results, and errors;
- persistence DDL agreement with API/read models beyond coarse table and column extraction.

Impact:

- a pack can pass structural, methodology, and first-pass artifact validation and still fail implementation;
- generated DTOs and handlers still need deeper semantic, compile, and runtime agreement checks.

Next action:

- complete the first-pass artifact semantic validator rollout;
- add full JSON Schema and OpenAPI tooling when chosen;
- add codegen compile checks once package roots exist;
- add backend DTO/handler agreement checks with the backend implementation packets.

### P0.3 Codegen is not chosen

The target manifests exist in 18 packs, but the generator command and output layout are not fixed.

Impact:

- contract-to-TypeScript/Java flow remains manual;
- drift cannot be caught in CI.

Next action:

- decide one codegen path for JSON Schema/OpenAPI/command YAML;
- update [[ApplicationShell/spec-system]] with the command;
- add generated-file checks to `08-quality`.

### P0.4 Backend exact library references are incomplete

The resource rollout carried these forward intentionally:

- JT400 package/class usage;
- Avatica server/client usage;
- Spring backend package structure;
- Jena/SHACL validation usage;
- no-mock fixture resources.

Impact:

- backend specs describe intent but still lack enough class-level implementation detail for cold packets.

Next action:

- create backend library leaf resources only after exact class/package usage is selected;
- bind each leaf to the backend spec that consumes it.

### P0.5 No-mock fixtures are missing

Needed fixture lines are not present yet:

- IBM i metadata discovery rows;
- Calcite schema model fixture;
- Avatica URL/login/query fixture;
- user/profile/session fixture;
- validation issue fixture;
- operation progress/log fixture.

Impact:

- flow specs cannot become executable E2E checks;
- backend checks can only be described, not run.

Next action:

- add fixture packs per activity and backend module;
- link each fixture from `testingDeps`.

### P0.6 Contract gaps remain open in every pack

Every contract pack has `open-gaps.md`. Some gaps are minor naming/tooling items, but several are implementation blockers.

Impact:

- contract packs are useful planning assets, not final cold packets.

Next action:

- close gaps in waves by product slice;
- do not remove a gap until its unblock condition is resolved in a spec, contract artifact, or test fixture.

## SemanticShell weak points

### Product and glossary

Strong:

- main shell terms now include ActivityBar, ExplorerPane, EditorArea, SecondarySideBar, Inspector, Panel, OverlayHost, OperationDialog, and CommandBar.

Weak:

- glossary terms are not linked back to component specs yet;
- it does not show a region diagram inline;
- product notes are intentionally short and depend on deeper specs.

Next action:

- add a compact shell-region diagram and backlinks from terms to component specs.

### Architecture

Strong:

- boundaries, contribution model, state model, event bus, registries, and editor surface model are present;
- graph surface direction is aligned with Graphtool/React Flow resources.

Weak:

- `editor-surface-model` and graph resources still say exact package root is provisional;
- auto-layout package choice is not fixed;
- startup registration order is still spread across contracts rather than one executable bootstrap spec;
- framework-versus-contribution responsibility is clear in prose but not enforced by code structure.

Next action:

- add a SemanticShell bootstrap contract;
- add target package map under `ApplicationShell/frontend`;
- choose graph layout dependency or mark it explicitly out of V1.

### Contract packs

Strong:

- command, state, event, saved state, overlay, surface, graph, UI binding, selection, contribution, handoff, and theme packs exist;
- schemas/examples/tests are present enough for orientation.

Weak points from open gaps:

- command request kind placement is not decided;
- patch semantics are not decided;
- event ordering and product event registration are not decided;
- saved-state contents and action variants are not fixed;
- disabled-command conflict checks during operations are not fixed;
- schema runner, generated TS layout, and cross-pack validation order are not fixed across most surface/contribution packs;
- theme density values and generated command are not fixed.

Next action:

- one contract-hardening wave for runtime contracts;
- one contract-hardening wave for surface/contribution contracts;
- one frontend tooling wave for generation and lint enforcement.

### Frontend shell/components

Strong:

- shell components now exist as individual specs under [[ApplicationShell/SemanticShell/05-frontend/components/app-shell]] and sibling component notes;
- UI binding, shadcn primitives, theme system, settings modal, OverlayHost, and OperationDialog are described.

Weak:

- component specs are not backed by actual React package files;
- selector naming and test ids are not normalized across all components;
- theme variables are not defined as a concrete CSS variable table;
- lint rules for disallowing raw primitive imports are described but not implemented;
- Storybook or equivalent component harness is not chosen.

Next action:

- write a shell-component implementation packet with file manifest, CSS variables, test ids, and import lint rules.

### Backend/platform runtime

Strong:

- command runtime, backend validation, handoff runtime, and manual save/restore are named as SemanticShell platform concepts.

Weak:

- backend transport and package shape are not scaffolded;
- command runtime contracts are not wired to a real server framework;
- validation is still described abstractly at platform level.

Next action:

- keep platform backend minimal;
- let LeumitDB define concrete backend modules while SemanticShell keeps generic command/validation rules.

## LeumitDB weak points

### Product and activities

Strong:

- LeumitDB is now clearly a product using SemanticShell;
- activities are split into Connections, Metadata Catalog, Virtual Databases, and Management;
- connections and metadata catalog responsibility are separated correctly.

Weak:

- the activity model is still mostly spec-level, not a registered contribution artifact;
- activity layout diagrams/mocks are not yet created from reusable Excalidraw primitives;
- E2E selectors exist but are not checked against real components.

Next action:

- create contribution registration JSON/YAML for activities;
- add Excalidraw activity diagrams after reusable primitives are settled;
- wire selectors into component specs.

### Flows

Strong:

- flows are organized by activity;
- connection profile flow now states username/password are set in Connections;
- metadata import/refresh uses active runtime connection only;
- Avatica JDBC connection flow uses connection profile name in the JDBC URL and LeumitDB username/password for client login.

Weak:

- many flows still read like behavior notes rather than test scripts;
- exact expected API calls, command ids, request bodies, and final UI assertions are missing in several flows;
- failure cases are not fully enumerated per step.

Next action:

- convert each flow to Given/When/Then plus exact command/API fixture references;
- start with Connections, Metadata Catalog import/refresh, Avatica JDBC connect/query, and compile/publish.

### Connections and users

Strong:

- connection profiles are per user;
- IBM i username/password belong to the IBM i connection profile;
- frontend/Avatica user login is separate from IBM i credentials;
- active runtime connection is per logged-in browser session.

Weak points from contract gaps:

- password hashing/work factor/migration are not fixed;
- frontend session mechanism is not fixed;
- bootstrap admin creation is not fixed;
- active runtime connection storage is not fixed;
- encrypted IBM i password format and key rotation are not fixed;
- JT400 JDBC properties/timeouts need backend implementation detail;
- current-active endpoint versus derived frontend state still needs alignment.

Next action:

- write one backend security/profile implementation spec with concrete Java classes, DDL, API paths, and no-mock tests;
- avoid adding additional login modes unless the user explicitly asks.

### Metadata catalog

Strong:

- global metadata set model is captured;
- named sets organize references, not copies;
- input SQL names are properties of sets, not tree nodes;
- PF/LF/JLF/IX/table/view inputs are imported and then treated as tables/views;
- virtual schema namespaces are one-level UI containers;
- graph projection uses area/schema containers.

Weak:

- exact L0 persistence schema is not fixed;
- import algorithm details need deeper transcription into implementation resources;
- `includeRelatedDerivedRelations` behavior is not fixed;
- IBM i SQL-visible type mapping still has policy decisions for edge types;
- no fixture pack proves imports for PF, LF, JLF, IX, table, and view cases.

Next action:

- create the L0 metadata implementation packet before coding catalog UI;
- include exact QSYS2 query snippets, object-type resolution, related-entity import rules, and fixtures.

### Virtual database authoring/runtime

Strong:

- virtual database authoring is separated from metadata catalog;
- SQL/code, graph, table, and form surfaces are assigned by node class;
- compile/publish/serve concepts are separated from catalog import.

Weak:

- virtual database persistence model is still not concrete enough;
- generated Calcite JSON model persistence/download policy is not fixed;
- field mapping and relationship set DTOs are still thin;
- compile/publish backend handlers are not tied to exact command payload schemas.

Next action:

- harden virtual database model contracts before writing compile/publish packets.

### Management and Avatica

Strong:

- Management activity hosts server runtime and JDBC URL preview;
- JDBC URL contract exists;
- Avatica user/password are separate from IBM i profile credentials.

Weak:

- exact Avatica dependency version and packaged helper module path are not fixed;
- driver property precedence and escaping rules for unusual values are not fixed;
- server lifecycle endpoints are not fully tied to backend code;
- operation progress/log transport is not fixed.

Next action:

- write exact Avatica server/client implementation spec with runnable examples and tests.

### Backend

Strong:

- backend specs now use per-module directories under [[ApplicationShell/LeumitDB/06-backend/README]];
- runtime overview, exact backend architecture, users, profiles, metadata, Calcite, Avatica, validation, commands, and save/restore are split.

Weak:

- all 17 backend module specs currently have empty `testingDeps`;
- package roots remain provisional;
- DDL, repository interfaces, service classes, controller classes, and exception mappings are not complete in most modules;
- Avatica request/session scoping needs implementation proof;
- Jena/SHACL rule file names and target mapping are not fixed.

Next action:

- backend Wave 2 should fill target file manifests, DDL, concrete class names, fixtures, and no-mock checks per module.

### Frontend

Strong:

- activity layouts are concrete enough for discussion;
- tree/editor/toolbar/sidebar/panel/overlay behavior is spelled out for main activities;
- UI binding abstraction is aligned with SemanticShell.

Weak:

- actual React host names are not fixed;
- graph projection DTO names are provisional;
- visual labels/icons/keyboard shortcuts/E2E ids need final naming pass;
- drag/drop and sort policy are not final;
- Excalidraw mocks are still pending.

Next action:

- write contribution registration artifacts and diagram primitives, then generate activity diagrams.

### Validation and handoffs

Strong:

- backend validation as semantic validation is included;
- proposals are reviewed/applied rather than directly changing saved data.

Weak:

- exact SHACL file names and rule ids are not fixed;
- frontend target mapping from validation paths is not complete;
- proposal diff path grammar is not final;
- external evidence ingestion and review diff rendering are not concrete enough.

Next action:

- harden validation issue contract and proposal contract after persistence schemas are fixed.

## Spec-system weak points

Strong:

- sufficient spec standard exists;
- resource and contract-pack standards exist;
- validation scripts exist.

Weak:

- the standard does not distinguish readiness levels yet;
- validators do not enforce the minimum behavior sections on all behavior specs;
- validators do not check that dependency links are meaningful rather than empty;
- contract semantic validation is first-pass only once the artifact validator rollout completes; deeper schema, OpenAPI, codegen, and backend agreement checks still remain;
- execution packet projection format is not implemented.

Next action:

- add readiness labels such as `draft`, `structured`, `contracted`, `cold-ready` only if the user wants a formal readiness ladder;
- otherwise keep status simple and add a generated readiness report command.

## Recommended next waves

### Wave 2A — Backend hardening

- close exact library leaves;
- fill no-mock fixtures;
- add DDL/repository/service/controller maps;
- harden users, connection profiles, metadata import, Calcite schema generation, Avatica server, and validation.

### Wave 2B — Contract semantic checks

- choose full JSON Schema and OpenAPI tooling;
- deepen inferred example/schema validation with a full JSON Schema engine;
- parse OpenAPI with a full parser and compare models where needed;
- map command payloads to backend DTO/handler names;
- add generated binding compile checks.

### Wave 2C — Flow-to-E2E conversion

- convert priority flows to Given/When/Then scripts;
- link fixtures and selectors;
- define exact API/command calls and UI assertions.

### Wave 2D — Frontend shell packet

- define package root and shell component file map;
- implement UI primitive enforcement rules;
- define theme CSS variables;
- add component harness/test plan.

### Wave 2E — Diagrams and mocks

- define reusable Excalidraw primitives;
- create activity diagrams for Connections, Metadata Catalog, Virtual Databases, and Management;
- add JSON Canvas navigation map after the activity list is stable.

## Plan disposition

[[ApplicationShell/plans/contract-pack-standard-rollout]] is complete as a rollout plan. Its unresolved items are carried forward here as Wave 2 work.

[[ApplicationShell/plans/resource-standard-rollout]] is complete as a resource-standard rollout. Its backend enrichment gaps are carried forward here as Wave 2A work.
