# Query Mode Plan — Calcite + IBM i Metadata

## Implement

1. Build `IbmiAuthoringContext` from catalog DTOs.
2. Include library list and naming mode in query session.
3. Autocomplete:
   - libraries/schemas
   - files/tables/views/logical files
   - members where member-aware query is supported
   - fields and aliases
   - key fields and likely join hints
4. Show warnings:
   - LF is join logical / browse-only for record-level access
   - CCSID 65535 text decode uncertain
   - system name differs from SQL long name
5. Generate Calcite schema projections from curated backend DTOs only; do not scrape UI state.

## Prove outcome

- Editor completion tests consume a fixed `IbmiAuthoringContext` fixture.
- Query preview shows selected naming mode and library list.
- Result grid uses text codec metadata for character fields.
