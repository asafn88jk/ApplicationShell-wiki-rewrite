# ApplicationShell Real Codegen Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the ApplicationShell codegen safety stub with deterministic generated TypeScript and Java contract artifacts for all declared contract-pack targets.

**Architecture:** Keep the existing manifest/root validation, then add a deterministic generator that derives generated file content from each contract pack's schemas, command catalogs, OpenAPI documents, examples, and manifest path. `--write` writes generated artifacts under the frozen generated roots; `--check` validates manifests and verifies checked-in generated files exactly match regenerated output.

**Tech Stack:** Node.js stdlib ESM, `node:test`, TypeScript generated source files, Java generated source files, existing Python/Node validators.

---

## File map

- Modify `ApplicationShell/tools/codegen/generate-contracts.mjs`: add generated content planning, write mode, and check-mode file-drift validation.
- Modify `ApplicationShell/tools/codegen/generate-contracts.test.mjs`: add RED/GREEN tests for write generation and stale generated output detection.
- Modify `ApplicationShell/codegen/README.md`: replace safety-stub wording with real generator behavior.
- Modify `ApplicationShell/tools/codegen/README.md`: document real write/check semantics.
- Generate files under:
  - `ApplicationShell/frontend/src/generated/contracts/**`
  - `ApplicationShell/backend/src/main/generated/java/**`
  - `ApplicationShell/backend/src/test/generated/java/**` if manifests declare test Java targets.

## Tasks

### Task 1: Add failing tests for real generation

- [x] Add a test that creates a temporary ApplicationShell layout with one contract pack, one schema, one TypeScript target, and one Java target.
- [x] Assert `runCodegenCli(['--write', '--root', appRoot])` writes both target files and includes the generated header plus contract/schema metadata.
- [x] Add a stale-check test that writes corrupted generated output and asserts `runCodegenCli(['--check', '--root', appRoot])` returns non-zero and reports stale generated output.
- [x] Run `node --test ApplicationShell/tools/codegen/*.test.mjs` and verify the new tests fail before implementation.

### Task 2: Implement deterministic generated artifact planning

- [x] Add pack metadata extraction from manifest path: owner, owner slug, contract pack name, pack root, and targets.
- [x] Collect local source artifacts from pack-local `schemas/`, `commands/`, `api/`, and `examples/` folders.
- [x] Generate TypeScript files containing frozen contract metadata, schema summaries/raw schemas, command catalog metadata/raw YAML, API document metadata/raw YAML, and example metadata/raw JSON.
- [x] Generate Java files containing package/class declarations and contract metadata constants/lists.

### Task 3: Implement write/check semantics

- [x] Make `--write` create directories and write every planned generated target.
- [x] Make `--check` require each generated target to exist and match regenerated content exactly.
- [x] Preserve existing manifest-root and duplicate-target validation.
- [x] Ensure generated files never import handwritten runtime modules.

### Task 4: Regenerate outputs and update docs

- [x] Run `pnpm --dir ApplicationShell/frontend codegen:contracts` to materialize all declared outputs.
- [x] Update `ApplicationShell/codegen/README.md` and `ApplicationShell/tools/codegen/README.md` so they no longer describe the tool as a write-nothing stub.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:check` to prove committed files match regenerated output.

### Task 5: Full verification

- [x] Run `pnpm --dir ApplicationShell/frontend codegen:test`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 120`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB --max-errors 200`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB --max-errors 200`.
- [x] Run `npm --prefix ApplicationShell/frontend run lint`.
- [x] Run `npm --prefix ApplicationShell/frontend run typecheck`.
- [x] Run `npm --prefix ApplicationShell/frontend test`.
- [x] Run `mvn -f ApplicationShell/backend/pom.xml test`.
- [x] Run `git diff --check`.

## Acceptance

- [x] `codegen:contracts` writes generated files.
- [x] `codegen:check` fails on missing or stale generated files.
- [x] Generated artifacts are deterministic and confined to generated roots.
- [x] Codegen docs no longer call the implementation a safety stub.
