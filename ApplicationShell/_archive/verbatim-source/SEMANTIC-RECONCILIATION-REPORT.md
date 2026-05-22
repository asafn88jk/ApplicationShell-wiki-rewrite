# Semantic Reconciliation Report

## Summary

This pass preserved the uploaded ApplicationShell source material verbatim, reconciled core governance/index documents, added source-material links to active documents where matching recovered material exists, and generated focused recovery notes for UI intent, command/API intent, boundary invariants, and domain reference material.

## Required roots verified

- `ApplicationShell/` — present
- `ApplicationShell/_archive/` — present
- `implementations/leumitdb/` — present
- `materials/` — present

## Source material preservation

The original uploaded ApplicationShell tree was copied verbatim to:

- [[_archive/verbatim-reconciliation-source/ApplicationShell/README]]

This location is source material. Its path does not classify content as stale or invalid.

## Rewrites performed

Core documents rewritten in normalized current language:

- `README.md`
- `spec-system.md`
- `implementation-guardrail-authority.md`
- `SemanticShell/README.md`
- `LeumitDB/README.md`

Generated reconciliation notes:

- `SemanticShell/08-quality/reconciled-boundary-invariants.md`
- `LeumitDB/05-frontend/reconciled-ui-intent.md`
- `LeumitDB/04-contracts/reconciled-command-api-intent.md`
- `LeumitDB/03-architecture/reconciled-domain-intent.md`

## Counts

| Item | Count |
|---|---:|
| Active Markdown files scanned | 340 |
| Recovered/archive Markdown files scanned | 475 |
| Active pages linked to recovered source material | 170 |
| High-signal UI sources identified | 318 |
| Boundary/invariant candidate sources identified | 559 |
| Command/API candidate sources identified | 785 |
| Materials domain-reference files identified | 105 |
| Broken material symlinks removed for ZIP packaging | 5 |
| Unresolved stale implementation-path references in active docs | 0 |

## Reconciliation policy applied

- Recovered material was evaluated by content signals, not by archive path.
- Cold-execution packet mechanics were not promoted as active governance.
- Current implementation proof remains under `implementations/leumitdb`.
- Old `ApplicationShell/frontend`, `ApplicationShell/backend`, and codegen roots are not current implementation proof.
- UI wireframes, control manifests, domain behavior, boundary corrections, commands, APIs, schemas, examples, and validation rules were treated as high-value recovery signals.

## Next pass

Use this output for manual verification of the recovered semantic content. After that, apply the separate wiki rewrite prompt to transform the reconciled tree into feature/contribution/entity/index pages.
