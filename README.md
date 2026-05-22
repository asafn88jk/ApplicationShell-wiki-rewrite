# ApplicationShell Wiki Rewrite

This package rewrites the semantically reconciled ApplicationShell source tree into a homogeneous Obsidian wiki graph.

## What changed

- Preserved the prior `ApplicationShell/` tree and selected source roots verbatim under `ApplicationShell/_archive/verbatim-source/`.
- Rewrote active documentation into normalized, paraphrased wiki pages with frontmatter identities and `sourceMaterial` links.
- Split SemanticShell platform slots from LeumitDB contribution instances.
- Created vertical LeumitDB feature hubs and feature-local contract pages.
- Materialized graph-addressable entities for commands, UI surfaces, DTOs, backend handlers, guardrails, tests, schemas, operations, decisions, codegen chains, and generated artifacts.
- Generated indexes, audit reports, and validators.

## How to open in Obsidian

Open this directory as an Obsidian vault:

```text
ApplicationShell-wiki-rewrite/ApplicationShell
```

Start from `ApplicationShell/README.md`, then use the generated indexes in `ApplicationShell/indexes/`.

## Indexes to inspect first

1. `ApplicationShell/indexes/Feature Index.md`
2. `ApplicationShell/indexes/Contribution Slot Index.md`
3. `ApplicationShell/indexes/LeumitDB Contribution Matrix.md`
4. `ApplicationShell/indexes/Command Inventory.md`
5. `ApplicationShell/indexes/UI Command Coverage.md`
6. `ApplicationShell/indexes/Codegen Inventory.md`
7. `ApplicationShell/indexes/Implementation Drift.md`
8. `ApplicationShell/indexes/Open Questions.md`

## Validators to run

From the `ApplicationShell` directory:

```bash
python3 tools/generate-doc-indexes.py
python3 tools/validate-doc-graph.py
python3 tools/validate-contribution-pages.py
python3 tools/validate-wikilinks.py
python3 tools/validate-codegen-graph.py
```

## Validation results from this package

- `validate-doc-graph.py`: PASS — validate-doc-graph: PASS
- `validate-contribution-pages.py`: PASS — validate-contribution-pages: PASS
- `validate-wikilinks.py`: PASS — validate-wikilinks: PASS
- `validate-codegen-graph.py`: PASS — validate-codegen-graph: PASS

## Reports containing unresolved issues

- `ApplicationShell/reports/unresolved-semantic-conflicts.md`
- `ApplicationShell/reports/implementation-drift-report.md`
- `ApplicationShell/reports/guardrail-gap-report.md`
- `ApplicationShell/reports/codegen-materialization-report.md`
- `ApplicationShell/reports/materials-usage-report.md`

## What not to treat as implementation truth

- Anything preserved under `ApplicationShell/_archive/verbatim-source/` is source material, not automatic current authority.
- Old `ApplicationShell/frontend/**`, `ApplicationShell/backend/**`, and `ApplicationShell/tools/codegen/**` paths are not treated as current implementation proof.
- Old manifests, old branch targets, `allowed_files`, `forbidden_files`, execution packets, or cold-execution mechanics are not treated as governance.
- Current implementation links point to `implementations/leumitdb/`; implementation proof requires a linked deterministic guardrail.
