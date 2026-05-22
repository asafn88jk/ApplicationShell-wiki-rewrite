# Virtual DB Model Contract Pack

This pack preserves the still-useful IBM i Calcite virtual DB model contracts that were previously stranded in the repository-root `contracts/packages/ibmi-calcite-virtual-db` mirror.

Authority rules:

- source/spec ownership remains in `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db`;
- executable contract evidence lives in `implementations/leumitdb/contracts/**`;
- repository-root `contracts/packages/**` is forbidden stale authority.

The copied `.model.jsonc` files are retained as model-dialect source material until they are promoted to stricter JSON Schema packs or replaced by generated implementation contracts.
