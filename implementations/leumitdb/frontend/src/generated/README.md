# Generated frontend root

This tree is reserved for committed generated output only.

Current state for packet C01 (2026-05-21): no frontend API clients or DTOs have
been generated in this repository. Empty pack directories and `.gitkeep`
markers were removed so product code cannot mistake placeholders for generated
contracts.

Until a generator and stale-output check are committed, frontend API adapters
must import shared source contract types from:

```text
contracts/frontend-api/source/frontend-api.contract.ts
```

When real generation exists, generated LeumitDB frontend outputs may be written
under:

```text
frontend/src/generated/contracts/leumitdb/**
```

Generated files must include generator provenance and must not import handwritten
runtime modules from `frontend/src/clients/leumitdb/api/**`.
