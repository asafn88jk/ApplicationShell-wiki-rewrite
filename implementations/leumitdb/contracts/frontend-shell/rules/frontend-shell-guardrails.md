# Frontend Shell Guardrails

Status: Wave 1 audit skeleton. This file records contract intent only; it does not migrate frontend implementation.

## Canonical shell rules

- Product UI must dispatch declared commands for backend-changing actions.
- Frontend code must not define local shadows of command DTOs or API DTOs once generated contracts are active.
- Direct `fetch` calls are forbidden outside generated adapters or explicitly approved runtime infrastructure.
- Command buttons must map to declared commands and expose stable selectors/test ids through the shell contract.
- Table cell value paths, graph gesture mappings, and editor save behavior must be traceable to generated or source contracts.
- Raw React Flow usage belongs behind a graph runtime adapter boundary, not product feature surfaces.

## Future strict checks

1. Fail local command/API DTO shadows.
2. Fail direct fetch outside generated adapters.
3. Fail undeclared command buttons.
4. Fail backend writes outside command dispatch.
5. Fail raw React Flow imports outside the graph runtime adapter boundary.
6. Fail stale selector/test-id documentation once generation exists.

## Wave 1 non-goals

- Do not rewrite frontend features.
- Do not introduce generated adapters.
- Do not change package scripts or package manifests.
