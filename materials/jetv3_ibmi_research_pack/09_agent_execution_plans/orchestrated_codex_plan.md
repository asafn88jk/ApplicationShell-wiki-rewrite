# Orchestrated Codex Execution Plan

## Branches

- `feat/ibmi-domain-model`
- `feat/ibmi-qsys2-catalog`
- `feat/ibmi-jt400-record-format`
- `feat/ibmi-text-codec-hebrew`
- `feat/ibmi-workbench-ui-native-terms`
- `feat/ibmi-query-authoring-context`
- `integration/ibmi-professionalization`

## Lane 1 — Domain model

Implement DTOs and terminology mapping. Prove with serialization snapshots.

## Lane 2 — QSYS2 catalog

Implement SQL-backed catalog services. Prove with mocked QSYS2 rows and fixture snapshots.

## Lane 3 — JT400 native access

Implement connection diagnostics and record format retrieval. Prove with mocked JT400 adapters and optional real-system profile.

## Lane 4 — CCSID/Hebrew codec

Implement text decode pipeline. Prove with byte fixtures and UI alternate previews.

## Lane 5 — Frontend workbench

Implement native tree, file header, field grid, inspector drawer, diagnostics panel. Prove with screenshots and component tests.

## Lane 6 — Query authoring context

Feed Calcite/SQL editor autocomplete from IBM i-native catalog: libraries, files, members, record formats, fields, aliases, keys. Prove with autocomplete fixture tests.

## Integration branch

Merge only after each lane provides:

- tests passing
- screenshot or API snapshot evidence
- no generic replacement of IBM i native terms
- documented limitations
