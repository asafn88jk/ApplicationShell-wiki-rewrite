---
id: workbench-contribution-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md
testingDeps: []
---

# Workbench Contribution Contract Pack Tests

## Exact schema checks

- `examples/contribution-manifest.valid.yaml` must pass `schemas/contribution-manifest.schema.json`.
- `examples/contribution-manifest.invalid.yaml` must fail `schemas/contribution-manifest.schema.json` because ids, labels, activity list, surface binding list, command list, and extra region declarations are invalid.
- `examples/custom-renderer.valid.yaml` must pass `schemas/contribution-manifest.schema.json`.
- `examples/custom-renderer.invalid.yaml` must fail `schemas/contribution-manifest.schema.json` because the render adapter kind, component reference, surface bindings, and unmanaged region declaration are invalid.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.
- YAML syntax: `python3 -c "import pathlib,yaml; [yaml.safe_load(p.read_text()) for p in pathlib.Path('ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract').rglob('*.yaml')]"`.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/contributions/WorkbenchContributionRegistry.ts`
- `ApplicationShell/frontend/src/semantic-shell/contributions/contributionManifestTypes.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/renderAdapterRegistry.ts`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/contributions/WorkbenchContributionRegistry.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/renderAdapterRegistry.test.ts`

## Required assertions

- Startup fails for duplicate ids, missing activity references, missing command references, or missing surface bindings.
- Contributions cannot declare new shell frame regions or unmanaged panes.
- Render adapters are narrow and bind to shell-owned surface hosts.
