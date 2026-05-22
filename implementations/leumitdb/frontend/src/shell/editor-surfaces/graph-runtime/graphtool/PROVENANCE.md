# Graphtool Runtime Provenance

Source donor reviewed: `/Users/anahum/git/JETv3/donors/graphtool`.

This implementation uses an adapted Graphtool projection boundary rather than vendoring the donor app. The imported concept is the donor's graph-projection contract: semantic nodes and edges are normalized before being rendered by the host runtime. The leumitdb implementation owns the adapter in `graphtoolProjectionAdapter.ts` and maps the projection into React Flow nodes and edges.

Donor files inspected for the adaptation decision:

- `DONOR_ONLY.md`
- `AGENTS.md`
- `GRAPH_PROJECTION_CONTRACT.md`
- `GRAPH_CONTRACTS.md`
- `GRAPH_MODES.md`
- `semantic-inventory/inventory.json`
- `src/GraphtoolRoot.tsx`

No donor demo routing or demo state is used at runtime. The adapter consumes leumitdb graph DTO data supplied by `GraphSurfaceHost`.
