# Performance Budget

## Budgets

| Use case | Target size | Hard warning | Fallback |
|---|---:|---:|---|
| SQL query editor | 100 KB | 500 KB | disable expensive semantic completions |
| SQL generated preview | 500 KB | 2 MB | read-only + no full lint |
| Normalized HTML | 1 MB | 5 MB | read-only preview + chunked decorations |
| DSL documents | 250 KB | 1 MB | parser only, backend lint on save |
| Gauge specs | 250 KB | 1 MB | fold/lint throttling |
| Repo source viewer | 1 MB | 5 MB | read-only plain text mode |

## Performance rules

- Mount `EditorView` once.
- Use `Compartment.reconfigure` for dynamic config.
- Use incremental parsing.
- Debounce backend completion/validation.
- Cancel stale requests.
- Map diagnostics by document version.
- Avoid full-document decoration rebuilds on every transaction.
- Keep tooltip rendering lazy.
- Cap completion list size by section.
- Use backend pagination/chunking for huge context.

## Stress tests

- 1 MB normalized HTML open.
- 5 MB plain source open.
- 1000 diagnostics.
- 10,000 semantic anchors.
- Large SQL context with 100 schemas, 1000 relations, 50,000 columns.
- Reconfigure profile 100 times without memory growth.
- Open/close editor 100 times.

## Fallback behavior

When budget exceeded:

- show warning in status bar;
- disable expensive decorations;
- disable automatic backend validation;
- require manual validate;
- collapse large anchor sets;
- switch to plain text read-only where needed.
