---
id: semantic-shell.contract.graph-runtime
kind: contract-pack
contractKind: schema
status: draft
owner: SemanticShell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Graph Runtime Contract

## Purpose

Define the greenfield graph runtime contract that turns a graph gesture into a backend command candidate, receives the backend verdict, and refreshes the projected graph model.

## Contract Boundary

The frontend graph host owns session-only view state such as selection, layout hints, viewport, and focused handles. Durable semantic changes are represented as command candidates and sent to the backend command runtime.

## Runtime Flow

```text
graph projection
  -> user gesture
  -> graph command candidate
  -> generated local hint
  -> backend command verdict
  -> validation issues or changed resources
  -> graph reprojection
```

## Required Models

- `GraphSurface`: projected nodes, edges, diagnostics, supported modes, and command bindings.
- `GraphCommandCandidate`: typed candidate emitted from gestures such as connect, delete edge, edit relationship, or validate graph.

## JETv3 Greenfield Parity

This pack covers the reusable runtime envelope from the donor graphtool without importing donor implementation code. Product-specific graph behavior is expressed through contract ids, command ids, renderer keys, and backend projection ids.
