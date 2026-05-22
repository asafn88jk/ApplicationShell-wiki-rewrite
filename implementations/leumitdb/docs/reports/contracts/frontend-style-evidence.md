# Frontend and Theme Shell Contract Evidence

Status: implemented-existing for the current implementation guardrail boundary.

## Contract packs

- Frontend shell manifest: `contracts/frontend-shell/contract-pack.json`
- Frontend guardrails: `contracts/frontend-shell/rules/frontend-shell-guardrails.md`
- Theme shell manifest: `contracts/theme-shell/contract-pack.json`
- Theme decisions: `contracts/theme-shell/rules/theme-shell-decisions.md`

## Executable guardrails

- `node tools/policy-check/run.mjs`
- `depcruise frontend/src --config .dependency-cruiser.cjs`
- `uvx semgrep --config .semgrep.yml frontend/src backend/src/main/java ../../ApplicationShell/SemanticShell ../../ApplicationShell/LeumitDB ../../ApplicationShell/spec-system.md ../../ApplicationShell/implementation-guardrail-authority.md`
- `node tools/semantic-shell-guard/run.mjs`
- frontend tests covering shell layout, operation dialog, panel, UI import boundary, and theme settings.

## Decisions enforced or made explicit

1. Density names at shell boundaries are `compact` and `comfortable`; lower-level `regular` must normalize to `comfortable` at adapters.
2. Dedicated status region is deprecated; compact status belongs in the Top Bar.
3. Primitive vocabulary is centralized behind shell/theme wrappers.
4. Local command/API DTO shadows, direct fetch outside generated adapters, undeclared command buttons, raw primitive imports outside wrappers, and raw React Flow outside the graph runtime adapter boundary are guarded by the current shell-policy/Semgrep/semantic-shell checks where implemented.

## Boundary

This evidence does not claim the UI is product-complete. It claims the current shell/theme guardrail boundary is executable and release-gate visible.
