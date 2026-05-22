# Wiki Rewrite Report

## Output root

```text
ApplicationShell-wiki-rewrite/
  ApplicationShell/
  implementations/
  materials/
  README.md
  WIKI-REWRITE-REPORT.md
```

## Generated content summary

| Item | Count |
|---|---:|
| Active Markdown pages | 528 |
| Verbatim archived files | 2445 |
| Verbatim archived Markdown files | 1768 |
| Feature hubs | 10 |
| Feature-local contract pages | 70 |
| SemanticShell slot pages | 15 |
| LeumitDB contribution pages | 85 |
| Command entities | 46 |
| UI entities | 17 |
| DTO entities | 42 |
| Backend handler / boundary entities | 60 |
| Guardrail entities | 16 |
| Test entities | 65 |
| Schema/model entities | 21 |
| Codegen entities | 3 |
| Generated artifact entities | 3 |
| Generated indexes | 20 |
| Reports | 11 |
| Validator/index tools | 5 |
| Active wikilinks | 7825 |

## Validation results

- `validate-doc-graph.py`: PASS — validate-doc-graph: PASS
- `validate-contribution-pages.py`: PASS — validate-contribution-pages: PASS
- `validate-wikilinks.py`: PASS — validate-wikilinks: PASS
- `validate-codegen-graph.py`: PASS — validate-codegen-graph: PASS

## Key unresolved items retained as review work

- `codegen.leumitdb.command-inventory` is marked `needs-review` because its generated target exists, while the historical command inventory source page is preserved in the archive and needs a current source-home decision.
- Legacy local frontend command IDs such as `connectConnectionProfile` are not promoted to canonical `commands.ibmi.*` command entities.
- Function-pack feature material is linked as domain/reference material, but implementation proof remains incomplete.

## Notes

- The original source material is preserved verbatim under `ApplicationShell/_archive/verbatim-source/`.
- `implementations/leumitdb/` was copied unchanged into the output root; implementation code was not moved into `ApplicationShell/`.
- `materials/` remains reference-only and is also represented in the archive for wikilinkable source citations.
