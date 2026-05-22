---
id: leumitdb-08-quality-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Curated local resource notes for specs in this section.

Rules:

- Use subfolders when a topic has multiple sources.
- One resource note references exactly one original source path.
- Resource notes adapt the useful model for these specs; they do not dump full donor files.
- Implementation-bearing specs link these notes instead of raw upstream paths.

Repeatable check:

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
```

## Fixture readiness links

- No-mock runtime fixture readiness: [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]]
- Runtime fixture packs live under `ApplicationShell/LeumitDB/06-backend/**/resources/fixtures/**`.
- Contract examples under `ApplicationShell/LeumitDB/04-contracts/**/examples/**` stay contract-only unless the readiness matrix explicitly promotes a separate runtime pack.
