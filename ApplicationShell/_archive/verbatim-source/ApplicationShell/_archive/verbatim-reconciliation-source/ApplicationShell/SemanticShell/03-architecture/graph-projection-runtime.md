# Graph Projection Runtime Architecture

## Goal

Greenfield the JETv3 graphtool projection pattern as a contract-first ApplicationShell runtime where graph projections are read models and graph gestures become backend command candidates.

## Flow

```text
semantic or product model
  -> projection service
  -> GraphProjection DTO
  -> GraphSurfaceHost
  -> gesture command candidate
  -> backend command router
  -> validation issues or applied result
  -> projection refresh
```

## Boundaries

- Graph projection DTOs are backend-owned read models.
- Frontend graph hosts may hold layout and selection state.
- Renderer adapters are shell-owned. Product code does not import renderer libraries directly.
- Relationship and dependency edits route through declared backend commands.

## Started Implementation

The first backend slice defines `GraphProjection`, `GraphCommandCandidate`, `GraphCommandRouter`, and `GraphProjectionValidationService` under `com.leumitdb.semantic.graph`.
