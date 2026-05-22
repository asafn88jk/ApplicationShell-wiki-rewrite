# Donor Feature Parity Slices — JETv3 Greenfield Scope

This file converts the remaining JETv3 parity rows into executable ApplicationShell acceptance slices. It intentionally avoids donor-source imports and treats `materials/repos/JETv3` as a scope reference only.

## Slice 10.1 — Database graph projection parity

- [x] Represent schema/table/view/column/relationship/dependency graph records as `GraphProjection` nodes and edges.
- [x] Validate projection node/edge required fields through SHACL.
- [x] Reject edges whose source or target endpoint is not a declared graph node.
- [ ] Add live database inventory extraction once the semantic authoring read API exists.

## Slice 10.2 — Ontology authoring graph parity

- [x] Reserve graph runtime model support for classes, properties, node shapes, property shapes, and authoring frames via required `type` on graph nodes/edges.
- [x] Route durable ontology authoring gestures through command candidates instead of local graph mutation.
- [ ] Add ontology-specific shapes after ontology authoring commands are introduced.

## Slice 10.3 — Graph metamodel graph parity

- [x] Store the initial graph metamodel assets under `backend/src/main/resources/semantic/graph-metamodel/`.
- [x] Validate graph metamodel fixtures through the Jena SHACL runtime.
- [x] Isolate renderer bindings behind `graph/react-flow/` adapter files.
- [ ] Generate graph-type-specific renderer bindings from semantic assets after the projection compiler exists.

## Slice 10.4 — Semantic inventory parity

- [x] Capture semantic inventory outputs as ApplicationShell specs/contracts instead of donor code.
- [x] Declare graph and client integration contract packs under `SemanticShell/04-contracts/`.
- [ ] Add runtime inventory export once command-runtime persistence is available.

## Slice 10.5 — Projection compiler parity

- [x] Add the greenfield validation boundary that converts runtime projections to RDF and validates them with SHACL.
- [x] Map SHACL reports back into platform validation issues.
- [ ] Add a full semantic-source-to-graph compiler after the semantic read API lands.

## Slice 10.6 — Client support parity

- [x] Add abortable client command adapter with correlation IDs.
- [x] Map cancelled requests to typed client errors.
- [x] Dispatch graph command candidates from graph host command bindings.
- [ ] Generate external provider packages after codegen emits concrete DTO modules.

## Acceptance rule

Runtime parity is complete for this branch only for the checked foundation items above. Unchecked items are documented follow-up acceptance slices and must not be represented as finished runtime parity in release notes or PR copy.
