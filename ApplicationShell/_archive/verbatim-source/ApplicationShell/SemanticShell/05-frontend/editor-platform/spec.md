---
id: platform.editor-platform
kind: platform-spec
status: draft
dependsOn:
  - platform.frontend-shell
  - platform.contract-kernel
  - platform.command-runtime
compatibleWith:
  - platform.app-shell@0.1
owns:
  - frontend/editor-platform/**
  - frontend/generated/editor/**
  - contracts/editor/**
  - ApplicationShell/SemanticShell/05-frontend/editor-platform/**
doesNotOwn:
  - contributions/**
  - backend/modules/**
reviewedAt: 2026-05-15
sourceMaterial:
  - materials/codemirror-implementation-pack/
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Editor Platform

## Purpose

Provide the reusable CodeMirror host, editor profile registry, generated editor bindings, and shell integration contracts used by workbench code editor surfaces.

The platform treats CodeMirror as a first-class shell surface implementation. SQL, normalized HTML, Gauge text, and future document languages are editor profiles, not separate editor frameworks.

## Non-Goals

- It does not define SQL, Calcite, IBM i, normalized HTML, Gauge, or automation semantics.
- It does not own backend validation or query execution.
- It does not create feature-local shell layout.
- It does not own saved-query or document persistence policy.
- It does not expose language-specific UI outside declared profile capabilities.

## Owned Paths

```text
frontend/editor-platform/**
frontend/generated/editor/**
contracts/editor/**
ApplicationShell/SemanticShell/05-frontend/editor-platform/**
```

## Dependencies

Allowed dependencies include CodeMirror packages, generated contract bindings, shell command dispatch, diagnostics stores, and approved shell controls.

Feature modules contribute profiles and providers through contracts. They do not fork the host component.

## Core Components

### JetCodeMirrorHost

`JetCodeMirrorHost` mounts one `EditorView` for the lifetime of the editor surface and reconfigures behavior through CodeMirror compartments.

The host owns:

- document binding
- editor lifecycle
- focus and selection bridge
- shell theme and density bridge
- read-only/editable state
- diagnostics rendering
- completion provider wiring
- hover provider wiring when supported
- toolbar action bridge
- editor status contribution

The host never calls feature backends directly. It dispatches declared commands and reads generated provider data.

### Editor Profile Registry

An editor profile declares:

- profile id
- language extension factory
- document model id
- supported commands
- completion providers
- diagnostics providers
- formatting providers
- hover providers
- read-only policy
- bidi/text-direction policy
- toolbar actions
- result panel target

Profiles are loaded by id. A feature module may contribute a profile, but the host applies it through the registry contract.

### Text Generic Profile

`text-generic` is the reference profile for platform behavior. It proves:

- mounting and disposal
- read-only behavior
- history
- search
- line numbers
- basic diagnostics plumbing
- shell theme integration
- bidi hooks
- toolbar bridge

It has no domain semantics.

## CodeMirror Rules

The host must use CodeMirror primitives instead of ad hoc editor state:

- `EditorState`, `EditorView`, extensions, facets, state fields, and compartments for configuration.
- `EditorState.readOnly` plus `EditorView.editable.of(false)` for read-only surfaces.
- change filters or transaction filters for protected/generated ranges.
- decorations for diagnostics, protected ranges, and semantic highlights.
- async completion sources with cancellation support.
- `@codemirror/lint` diagnostics for editor-local issue rendering.
- CodeMirror panels only for editor-local UI; shell-wide diagnostics, jobs, health, and result panels remain shell-owned.

## Shell Integration

The editor platform is a surface implementation under `platform.frontend-shell`.

The shell owns layout, panels, inspectors, overlays, and status regions. The editor host can contribute status facts and requested panel targets, but it cannot create unrelated panes.

Explorer panes that sit beside an editor still follow the shell rule: one explorer presents one hierarchy. An editor profile cannot add connection status, jobs, diagnostics, or runtime health nodes into a domain explorer tree.

## Diagnostics

Diagnostics are normalized before entering the editor.

Editor diagnostics require:

- document id
- profile id
- severity
- message
- source
- range in CodeMirror document offsets or an explicitly declared mapped coordinate space
- optional related object id
- optional command targets

Backend Java stack traces are not editor diagnostics. They may be attached to technical detail records in diagnostics panels when useful, but the editor receives user-actionable messages and exact locations.

## Completion

Completion providers are profile contributions. The platform provides cancellation, debouncing, result mapping, and stale-result protection.

The provider response may include labels, detail text, apply text, type, boost, source id, and stable object ids. Feature profiles decide what objects exist; the platform decides how to request and render completions.

## Bidi And Text Direction

Profiles declare bidi capability. The host wires CodeMirror bidi options and direction attributes, but domain-specific conversion remains outside the platform.

## Snapshot And Persistence Boundary

The editor platform does not define persistence or publication lifecycle. It edits a declared document target and dispatches declared commands. Feature modules define what save, validate, run, and compile mean.

## Backend Contribution

None directly. Backends contribute validation, completion, hover, formatting, and command handlers through generated contracts.

## Frontend Contribution

The platform provides the reusable host, profile registry, generated profile bindings, and reference profile.

## Validation And Testing

Required tests:

- host mounts and disposes one `EditorView`
- profile changes reconfigure through compartments
- read-only mode blocks edits and disables DOM editing
- diagnostics render from normalized ranges
- async completions cancel stale requests
- protected ranges block edits
- shell commands dispatch through declared command ids
- text-generic profile works without feature modules

## Generated Docs

Generate docs for editor profiles, provider contracts, command mappings, diagnostics range policy, toolbar actions, and selector/test-id catalog.

## Compatibility

Targets `platform.app-shell@0.1`.
