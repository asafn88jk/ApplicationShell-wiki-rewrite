---
id: codemirror-function-packs-rollout-2026-05-19
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/LeumitDB/04-contracts/function-packs.md
testingDeps: []
---

# CodeMirror Function Packs Rollout Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a reusable SemanticShell CodeMirror 6 code-editor platform and adopt LeumitDB admin-only Function Packs without bloating UI or permission scope.

**Architecture:** SemanticShell owns the reusable CodeMirror host, language registry, completion/lint contracts, and issue routing. LeumitDB contributes SQL and Java providers plus an admin-only Function Packs module. Function packs are versioned published assets usable by VDB SQL; regular users do not author Java.

**Tech Stack:** CodeMirror 6, React, SemanticShell editor surfaces, LeumitDB command runtime, Spring Boot backend, Java compiler API, Calcite function registration.

---

## Global constraints

- [x] No user-authored Java; Function Pack authoring is admin-only.
- [x] No marketplace, dependency-management UI, broad plugin system, or dashboard UI.
- [x] Do not introduce groups/teams/ACLs or non-password authentication.
- [x] CodeMirror reusable host belongs in SemanticShell.
- [x] SQL and Java provider implementations belong in LeumitDB contributions.
- [x] UI uses editor-top blocking issue banner, operation dialog/logs, and code range highlights; no diagnostics pane proliferation.
- [x] Every resource note is curated/adapted, one source per leaf resource file.

## Lane A — CodeMirror 6 resource curation

Owner: resource/scanning subagent or main thread.

- [x] A1. Inspect CodeMirror 6 local repo at `materials/repos/codemirror6`.
- [x] A2. Curate leaf resource for CodeMirror editor state/view core.
- [x] A3. Curate leaf resource for CodeMirror language support and language data.
- [x] A4. Curate leaf resource for CodeMirror autocomplete.
- [x] A5. Curate leaf resource for CodeMirror lint integration.
- [x] A6. Link new resources from `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/README.md` or create the README if absent.
- [x] A7. Keep only implementation facts needed by the shell code editor platform.

## Lane B — SemanticShell reusable code editor platform

Owner: main integration.

- [x] B1. Add/extend SemanticShell architecture spec for reusable CodeMirror editor surface.
- [x] B2. Add `code-editor-surface-contract` contract pack with schemas for binding/language/provider IDs.
- [x] B3. Specify CodeMirror host responsibilities: document state, dirty state, read-only mode, language extension, completion provider, lint/issue provider, command bindings.
- [x] B4. Specify provider boundary: shell invokes provider contracts; contributions implement providers.
- [x] B5. Specify code-range secondary selection and editor-top blocking issue routing.
- [x] B6. Add target implementation files for `CodeEditorHost`, `CodeLanguageRegistry`, `CompletionProviderRegistry`, `IssueProviderRegistry`, and tests.

## Lane C — LeumitDB SQL authoring migration

Owner: main integration.

- [x] C1. Update LeumitDB SQL code editor specs to bind to SemanticShell code editor surface.
- [x] C2. Keep SQL completion provider in LeumitDB, backed by VDB/L0 model.
- [x] C3. Keep SQL validation/compile issues in LeumitDB, routed through shell code-range targets.
- [x] C4. Remove language-host wording that makes SQL editor LeumitDB-owned shell infrastructure.
- [x] C5. Add acceptance checks for SQL authoring using the generic code editor host.

## Lane D — LeumitDB admin-only Function Packs

Owner: product/backend subagent or main thread.

- [x] D1. Add Function Packs product/architecture scope as admin-only module, not a broad plugin system.
- [x] D2. Add Function Packs contract pack with model schema for function pack, version, source file, exported function, and commands.
- [x] D3. Add frontend activity/tree/editor description using SemanticShell code editor surface with Java language.
- [x] D4. Add command ids: create function pack, save function source, compile function pack, publish function pack, retire function pack.
- [x] D5. State published function packs are visible/usable by authenticated users and version-pinned by compiled VDB artifacts.
- [x] D6. State regular users can use published functions in SQL but cannot edit Java source.

## Lane E — Backend compile/publish/runtime integration

Owner: backend integration subagent or main thread.

- [x] E1. Add backend Function Pack service boundaries: source persistence, compile, manifest extraction, publish.
- [x] E2. Add Java compiler API resource/implementation guidance without broad sandbox/security subsystem.
- [x] E3. Add compiled VDB artifact dependency on function pack version IDs.
- [x] E4. Add Calcite runtime function registration guidance for published function pack versions.
- [x] E5. Add no-mock checks for admin compile/publish and VDB compile pinning.

## Lane F — Consistency and verification

Owner: main thread.

- [x] F1. Search and remove contradictory “function packs deferred/out of scope” language.
- [x] F2. Search for forbidden/bloated wording and UI patterns.
- [x] F3. Run JSON parsing and ApplicationShell validators.
- [x] F4. Run `git diff --check -- ApplicationShell`.
- [x] F5. Update this plan checkboxes to reflect completed work.
- [x] F6. Report adopted, deferred, and still-open items.
