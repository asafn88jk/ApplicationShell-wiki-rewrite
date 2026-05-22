# SemanticShell Frontend Five-Phase Implementation Pack

Generated: 2026-05-19  
Repository: `asafn88jk/appshell`  
Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`

## Purpose

Cash out the five-phase implementation sequence from the review of commit `4c14242e433854a03ffd3824ca98773b53cc28c2` into cold-executable, multi-agent Markdown artifacts.

The pack converts the current verdict into implementation lanes:

1. Make SemanticShell runnable.
2. Implement registry seams.
3. Implement `SurfaceHostShell` and built-in surface hosts.
4. Wire a LeumitDB fixture contribution.
5. Connect backend/API and command paths.

## Artifact order

Execute in this order:

1. `PHASE-01-semantic-shell-runnable-scaffold.md`
2. `PHASE-02-registry-seams.md`
3. `PHASE-03-surface-hosts-and-stub-hosts.md`
4. `PHASE-04-leumitdb-fixture-contribution.md`
5. `PHASE-05-backend-api-command-integration.md`
6. `VERIFIER-CHECKLIST.md`

## Integration rule

Do not merge a later phase until every acceptance criterion and handoff output from the previous phase exists.

## Shared branch and workspace rules

- Work in a clean checkout of `asafn88jk/appshell`.
- Start from commit `4c14242e433854a03ffd3824ca98773b53cc28c2` or a descendant of it.
- Create branch `feat/semantic-shell-frontend-mvp`.
- Use repo-relative paths only.
- Do not edit archived pre-split specs under `ApplicationShell/_archive/**`.
- Do not edit older `docs/specs/**`.
- Do not add product-owned shell frames, product-owned theme providers, local product CSS systems, or raw Radix/shadcn imports outside shell primitive wrappers.
- Do not invent new product behavior. Implement the current SemanticShell/LeumitDB frontend boundary.

## Common validation commands

Run after every phase once the frontend package exists:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB
```

Before the frontend package exists, run only the Python validation commands that are present and applicable.

## Integration outputs

The complete pack is successful when the repo has:

- a runnable Vite React frontend under `ApplicationShell/frontend`;
- SemanticShell shell frame and components;
- SemanticShell registry seams;
- built-in editor surface hosts;
- a fixture-backed LeumitDB contribution;
- command/API adapter seams;
- tests proving primary selection to editor surface to secondary selection flow;
- lint gates preventing raw primitive imports, direct fetch in surfaces, local product theme providers, undeclared command buttons, and unmanaged panes.
