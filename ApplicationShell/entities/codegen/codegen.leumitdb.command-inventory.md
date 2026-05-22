---
id: codegen.leumitdb.command-inventory
kind: codegen
owner: LeumitDB
status: needs-review
proofStatus: needs-review
source:
- ApplicationShell/_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md
generator:
- implementations/leumitdb/tools/contract-kernel/validate-command-inventory.mjs
generatedTargets:
- implementations/leumitdb/contracts/commands/source/command-inventory.generated.json
consumers:
- implementations/leumitdb/tools/contract-kernel/validate-command-handler-coverage.mjs
- implementations/leumitdb/docs/reports/contracts/commands-evidence.md
guardrails:
- '[[guardrail.command-inventory-strict]]'
- '[[guardrail.command-handler-coverage]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# LeumitDB Command Inventory Codegen

## Chain

Source artifact → generator → generated artifact → consumer → freshness guardrail.

## Source artifact

- `ApplicationShell/_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md`

## Generator

- `implementations/leumitdb/tools/contract-kernel/validate-command-inventory.mjs`

## Generated targets

- `implementations/leumitdb/contracts/commands/source/command-inventory.generated.json`

## Consumers

- `implementations/leumitdb/tools/contract-kernel/validate-command-handler-coverage.mjs`
- `implementations/leumitdb/docs/reports/contracts/commands-evidence.md`

## Guardrails

- [[guardrail.command-inventory-strict]]
- [[guardrail.command-handler-coverage]]

## Classification note

The generated target and implementation guardrails exist, but the prior source artifact was moved into the verbatim archive during the wiki rewrite. It needs a current source-home decision before this chain can be classified as implementation-proven.
