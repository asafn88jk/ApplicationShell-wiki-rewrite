# Phase Plan

## Phase 0 — lock decisions

Lock:

- active runtime: `apps/web`;
- CodeMirror 6 as editor substrate;
- direct integration vs wrapper;
- editor profile API;
- SQL context DTO;
- diagnostics offset encoding;
- bidi metadata shape;
- normalized HTML projection contract;
- backend endpoint list.

## Phase 1 — platform host extraction

Implement:

- `JetCodeMirrorHost`;
- `EditorProfile`;
- `EditorProfileRegistry`;
- theme bridge;
- diagnostics bridge;
- generic toolbar/action contract;
- `text-generic` profile.

Acceptance:

- existing SQL editor behavior can be hosted through platform.
- mount-once lifecycle proven.
- theme and read-only reconfigure without remount.

## Phase 2 — SQL/Calcite profile

Implement:

- `sql-calcite` profile;
- local completion bridge using current namespace logic;
- backend completion/validation adapters;
- diagnostics mapping;
- hover/provenance shell.

Acceptance:

- fixed context fixture powers completions.
- backend mock diagnostics display.
- run disabled by capability flag.
- stale validation ignored.

## Phase 3 — bidi/Hebrew conformance

Implement:

- `BidiPolicy`;
- direction selector;
- isolate range support;
- Hebrew fixtures;
- CCSID metadata display hook.

Acceptance:

- forced LTR/RTL toggles do not mutate value.
- mixed Hebrew/Latin/numbers render safely.
- SQL and HTML fixtures pass.

## Phase 4 — normalized HTML profile

Implement:

- `html-normalized` profile;
- anchor decorations;
- protected ranges;
- sanitizer diagnostics mapping;
- diff/review surface.

Acceptance:

- protected range edits rejected.
- anchor hover opens provenance.
- edited projection validates through backend mock.

## Phase 5 — DSL/Gauge feasibility

Implement:

- minimal Lezer projection DSL grammar;
- Gauge profile prototype;
- fold/highlight/diagnostic fixtures.

Acceptance:

- DSL compiles to canonical JSON snapshot.
- Gauge unresolved step diagnostic works.

## Phase 6 — collaboration and LSP spikes

Implement spike only:

- `CollabAdapter`;
- Yjs proof;
- `@codemirror/collab` proof;
- mock LSP profile.

Acceptance:

- recommendation confirmed with repo constraints.
- no production collaboration enabled without authority contract.
