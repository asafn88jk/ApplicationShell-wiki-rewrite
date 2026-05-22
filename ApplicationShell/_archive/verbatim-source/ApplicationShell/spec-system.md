---
id: spec-system
status: source-active
kind: governance
owner: ApplicationShell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/spec-system]]"
---

# Spec System

## Purpose

The spec system keeps ApplicationShell useful as a source of product/platform intent while preventing documentation from becoming fake implementation authority.

## Executable truth rule

`ApplicationShell` is a specification/source-material tree. It is not the executable implementation root.

The current executable implementation truth is:

```bash
cd implementations/leumitdb
pnpm run check
pnpm run contracts:check
pnpm run contracts:release-gate
```

Removed implementation roots must not be cited as current proof:

- Removed current-proof path: `ApplicationShell/backend/**`
- Removed current-proof path: `ApplicationShell/frontend/**`
- Removed current-proof path: `ApplicationShell/codegen/**`
- Removed current-proof path: `ApplicationShell/tools/codegen/**`

Historical references to these paths may remain only when explicitly marked as historical, restored source material, or stale implementation-path evidence.

## Documentation authority rule

A document may describe intent. It proves implementation only when it links to current implementation files and deterministic guardrails.

Current proof comes from:

- implementation-side package scripts;
- contract-kernel checks;
- generated artifact stale checks;
- frontend and backend tests;
- dependency-cruiser;
- Semgrep;
- ArchUnit;
- Maven enforcer rules;
- SHACL/Turtle validation;
- CI scripts.

## Reconciliation rule

Recovered material must be evaluated by content, not directory name. `_archive` is a source-material location, not a semantic classifier.

Useful recovered material should be paraphrased into active specs with `sourceMaterial` links. Cold-execution packet mechanics, old exact file manifests, old target branches, and old implementation paths are not active governance.

## Spec sufficiency rule

A useful spec answers:

| Question | Required answer |
|---|---|
| What is it? | purpose and scope |
| Who owns it? | SemanticShell, LeumitDB, backend, adapter, shell, product, or contribution |
| Where does state live? | shell state, component state, server state, backend persisted state, semantic store, operation state, or runtime state |
| What starts it? | user action, command, lifecycle event, backend response, or validation result |
| What boundary is crossed? | UI model, command, API, DTO, event, schema, surface binding, persistence, or validation boundary |
| What can fail? | validation, permission, backend, unavailable environment, disabled command, runtime, or semantic validation |
| How is it checked? | deterministic guardrail, test, generated stale check, contract-kernel check, or explicit manual review |

## Current organization

This reconciliation pass preserves the current broad layout:

```text
SemanticShell/{01-product,02-flows,03-architecture,04-contracts,05-frontend,06-backend,07-adapters,08-quality,09-decisions}
LeumitDB/{01-product,02-flows,03-architecture,04-contracts,05-frontend,06-backend,07-adapters,08-quality,09-decisions}
```

A later wiki transformation may reorganize this into feature/contribution/entity/index pages.
