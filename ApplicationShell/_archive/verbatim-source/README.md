# ApplicationShell Semantic Reconciliation Output

This ZIP contains a conservative semantic reconciliation pass over `ApplicationShell`.

## What this pass did

- Verified required roots: `ApplicationShell/_archive`, `implementations/leumitdb`, and `materials`.
- Preserved the original uploaded `ApplicationShell` tree verbatim under `ApplicationShell/_archive/verbatim-reconciliation-source/`.
- Rewrote core governance/index documents in normalized current language.
- Added `sourceMaterial` links from active pages to matching recovered material where possible.
- Generated focused reconciliation notes for UI intent, command/API intent, boundary invariants, and domain reference material.
- Generated reconciliation reports.
- Added lightweight validators for this reconciliation pass.

## What this pass did not do

- It did not restructure the docs into the future wiki graph.
- It did not classify material as invalid merely because it lives in `_archive`.
- It did not promote old `ApplicationShell/frontend` or `ApplicationShell/backend` paths as current implementation proof.
- It did not treat cold-execution packet mechanics as active governance.

## Inspect first

1. `SEMANTIC-RECONCILIATION-REPORT.md`
2. `ApplicationShell/reports/semantic-reconciliation-report.md`
3. `ApplicationShell/reports/ui-intent-recovery.md`
4. `ApplicationShell/reports/boundary-invariant-recovery.md`
5. `ApplicationShell/reports/command-api-recovery.md`
6. `ApplicationShell/reports/unresolved-semantic-conflicts.md`

## Validators

Run from this ZIP root:

```bash
python3 ApplicationShell/tools/validate-reconciliation-links.py
python3 ApplicationShell/tools/validate-source-material-links.py
python3 ApplicationShell/tools/validate-no-stale-implementation-proof.py
```

## Next step

Review and correct the semantic reconciliation. Then apply the separate `rewrite_as_wiki_prompt.md` to transform the reconciled tree into the Obsidian/wiki graph structure.
