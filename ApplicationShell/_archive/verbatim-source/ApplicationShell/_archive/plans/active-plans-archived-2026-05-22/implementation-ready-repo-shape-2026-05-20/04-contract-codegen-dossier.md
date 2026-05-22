---
id: appshell-implementation-ready-contract-codegen-dossier-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/codegen/README.md
  - ApplicationShell/tools/codegen/README.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md
testingDeps:
  - ApplicationShell/tools/validate-contract-artifacts.py
---

# Lane OC-CODEGEN — Contract and Codegen Dossier

## Objective

Produce an offline implementation dossier and packet template for moving from contract-only packs and `.gitkeep` generated folders to real generated TypeScript contract artifacts and stale-output verification.

## Contractor and subagents

- Orchestrator-Contractor: OC-CODEGEN.
- Inventory subagent: inspect all target-files notes, generated folders, generator scripts, schemas, and examples.
- Dossier author subagent: write a complete contract/codegen implementation guide with concrete file paths and templates.
- Validator subagent: identify or add checks that prove generated outputs exist or are explicitly blocked.
- Quality subagent: verify no guide says "generate DTOs later" without blocker status and no target path remains unexplained.

## Owned files

- `ApplicationShell/codegen/README.md`
- `ApplicationShell/tools/codegen/README.md`
- `ApplicationShell/tools/codegen/generate-contracts.mjs`
- `ApplicationShell/tools/codegen/*.test.mjs`
- `ApplicationShell/frontend/src/generated/contracts/**` only by generator command or explicit generated-output fixture
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/04-contract-codegen-dossier.md`
- New allowed file: `ApplicationShell/codegen/implementation-ready-contract-codegen-dossier.md`

## Forbidden files

- Runtime handwritten files under `ApplicationShell/frontend/src/semantic-shell/**`
- Runtime backend files under `ApplicationShell/backend/src/main/java/**`
- Contract schemas except if Meta-Orchestrator creates a separate contract-owned integration task
- `.obsidian/**`

## Required dossier contents

Create `ApplicationShell/codegen/implementation-ready-contract-codegen-dossier.md` with these complete sections:

1. **Generated artifact inventory**
   - table of each contract pack, schema/example inputs, generated output path, and consumer.
2. **Generator behavior**
   - exact command, input discovery rules, output header, idempotence behavior, stale-output comparison behavior.
3. **TypeScript output template**
   - concrete example output for editor surface binding, code editor binding, graph instance/session/change, including exported type names.
4. **Import/consumer contract**
   - exact import paths handwritten code must use and forbidden imports from schema files.
5. **Dependency impact analysis**
   - if schema changes, which generated files, tests, examples, docs, and runtime hosts must change.
6. **Blocked outputs list**
   - any contract pack not yet generatable must be marked blocked with owner and unblock condition.

## Implementation tasks for next pass

### Task CODEGEN-01 — generated artifact inventory

Read every `codegen/target-files.md` under SemanticShell and LeumitDB contract packs. Create a table listing target path, contract pack, source schema/example, and current existence status.

Acceptance:

- AC-CODEGEN-01: Inventory includes editor-surface, code-editor-surface, and graph-surface target files.
- AC-CODEGEN-02: Generated paths currently represented only by `.gitkeep` are labeled `missing-generated-output`, not ready.

### Task CODEGEN-02 — generator ready gate

Either implement real generation for the first editor-surface/code/graph TypeScript types or explicitly mark the generator as blocked. The preferred implementation is to extend `generate-contracts.mjs` so it creates stable TypeScript type exports from local JSON Schema enough to unblock frontend imports.

Acceptance:

- AC-CODEGEN-03: `pnpm --dir ApplicationShell/frontend codegen:check` fails when expected generated outputs are missing or stale.
- AC-CODEGEN-04: `pnpm --dir ApplicationShell/frontend codegen:contracts` writes generated files only under `ApplicationShell/frontend/src/generated/contracts/**`.
- AC-CODEGEN-05: Generated files include a header declaring source schema and command.

### Task CODEGEN-03 — consumer template

Add exact TypeScript examples showing how `surfaceTypes.ts`, `CodeSurfaceHost`, and `GraphSurfaceHost` will import generated contract types without importing schema JSON or product modules.

Acceptance:

- AC-CODEGEN-06: Dossier contains concrete import statements and type aliases.
- AC-CODEGEN-07: Dossier states which handwritten files must change if generated type names change.

## Verification commands

```bash
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/editor-surface-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/graph-surface-contract
pnpm --dir ApplicationShell/frontend codegen:check
pnpm --dir ApplicationShell/frontend codegen:test
rg -n "missing-generated-output|Generated artifact inventory|TypeScript output template|Dependency impact analysis" ApplicationShell/codegen ApplicationShell/tools/codegen
```

If `pnpm install` is required, the contractor records the install command and lockfile changes in the handoff. Do not silently skip frontend commands.

## Contractor checklist

- [ ] Inventory current generated folders and `.gitkeep` files.
- [ ] Inventory every contract pack `codegen/target-files.md`.
- [ ] Confirm owned and forbidden files before editing.
- [ ] Choose exactly one codegen closure mode: Mode A real generation or Mode B blocked codegen.
- [ ] Produce or update the contract/codegen dossier.
- [ ] Add dependency impact analysis with coupled files/tests.
- [ ] Add generated-code security boundary checks.
- [ ] Add dependency security checklist results.
- [ ] Run verification commands or record blockers.
- [ ] Write lane handoff.

## Codegen closure mode

The lane must choose exactly one closure mode before editing.

### Mode A — Real generation

- [ ] Extend `ApplicationShell/tools/codegen/generate-contracts.mjs` to generate stable TypeScript files for editor-surface, code-editor, and graph-surface contracts.
- [ ] Generated files are written only under `ApplicationShell/frontend/src/generated/contracts/**`.
- [ ] Generated files include source schema path and generation command header.
- [ ] `--check` fails on missing output.
- [ ] `--check` fails on stale output.
- [ ] `codegen:test` covers write, check-pass, missing-output failure, stale-output failure, and forbidden path failure.
- [ ] Existing `.gitkeep` files are removed only when replaced by real generated files.
- [ ] Consumer import examples compile or are typecheck-ready.

### Mode B — Blocked codegen

- [ ] Do not create fake generated outputs.
- [ ] Mark codegen as `blocked`.
- [ ] Mark editor/code/graph implementation readiness as blocked.
- [ ] Add owner and unblock condition.
- [ ] Final handoff explicitly says the repo is not implementation-ready for generated-contract-consuming frontend implementation.

## Additional acceptance criteria

- [ ] The lane cannot satisfy AC-CODEGEN by writing documentation only unless it chooses Mode B and records blockers.
- [ ] `pnpm --dir ApplicationShell/frontend codegen:check` must fail when expected generated outputs are missing in Mode A.
- [ ] `pnpm --dir ApplicationShell/frontend codegen:check` must not be used as proof of generated artifacts in Mode B.

## Dependency security checklist

- [ ] Every new npm dependency uses an exact or bounded version, not `latest`, `*`, git URL, or tarball URL.
- [ ] Lockfile changes are reviewed and included in the handoff.
- [ ] `pnpm --dir ApplicationShell/frontend audit` is run when frontend dependencies change, or any exception is recorded.
- [ ] Every new Maven dependency has a declared version source: parent/BOM/property/direct version.
- [ ] `mvn -f ApplicationShell/backend/pom.xml test` is run when backend dependencies change.
- [ ] No postinstall/build-time code generation dependency is added without explicit justification.
- [ ] Dependency impact table includes security impact, transitive risk, and removal/fallback plan.
- [ ] Existing frontend `"latest"` dependency specifiers are either pinned during this plan or explicitly marked as a blocker to implementation-ready dependency security.

## Generated code security boundaries

- [ ] Generator writes only under `ApplicationShell/frontend/src/generated/contracts/**`.
- [ ] Generator rejects absolute output paths.
- [ ] Generator rejects `..` path traversal.
- [ ] Generator sanitizes schema-derived identifiers before using them as TypeScript names.
- [ ] Generator output contains types/constants only unless explicitly approved.
- [ ] Generated files do not import runtime product modules.
- [ ] Handwritten runtime code imports generated artifacts only through approved public barrel files.
- [ ] Generated files include source schema path and generation command in header.
- [ ] Stale-output check fails on manual edits or missing generated files.

## Dossier usability checklist

- [ ] Names exact files future implementation packets will edit.
- [ ] Names exact dependencies/packages/imports.
- [ ] Includes at least one concrete code/template example.
- [ ] Includes failure behavior.
- [ ] Includes test/verification guidance.
- [ ] Includes dependency impact table.
- [ ] Contains no unresolved TODO/TBD/later/appropriate-control wording.
- [ ] Lists remaining blockers instead of hiding them.

## Lane Definition of Done

- [ ] All owned files edited intentionally.
- [ ] No forbidden files touched.
- [ ] Codegen Mode A or Mode B selected and recorded.
- [ ] Missing generated outputs fail check or are explicitly blocked.
- [ ] Generated files have source/command header when Mode A is selected.
- [ ] Stale-output behavior is tested when Mode A is selected.
- [ ] Security boundary checks are satisfied or blockers recorded.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
