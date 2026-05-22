# Contribution Model

## Purpose

Define how features plug into the shell and why.

## Baseline

JETv3 already uses contribution registration:

```text
contribution
→ activities
→ explorers
→ content
→ commands
```

ApplicationShell keeps this shape for v1, but tightens meaning.

## Workbench Activity

A workbench activity is a mode with:

- activity metadata;
- explorer tree;
- content renderer;
- command ids.

For workbench activities, explorer and content are both required.

Reason:

- explorer owns primary object selection;
- content renders editor for selected node.

Non-workbench screens such as login or about are outside this model.

## Explorer

Explorer is a hierarchical tree of CRUD-able items.

Explorer provides primary selection. It does not own settings, diagnostics, jobs, or unrelated navigation.

## Content

Content is editor area host for the selected explorer node.

It chooses editor surface from selected node class.

Approved surface types include graph, code, table, and form/details editor surfaces.

## Command

Command is named action with optional icon, visibility, enabled check, and execute function.

Commands run through `CommandService` so shell behavior stays consistent.

## Contribution Shape

Current baseline shape:

```ts
type WorkbenchContribution = {
  id: string
  registerActivities(registry: ActivityRegistry): void
  registerExplorers(registry: ExplorerRegistry): void
  registerContent(registry: ContentRegistry): void
  registerCommands(registry: CommandRegistry): void
}
```

This may be refined after node-class contracts are stable.

## Rules

- Runtime knows registries and services.
- Contributions know feature UI and commands.
- Runtime must not import product feature code.
- Duplicate ids fail fast.
- Components are not registered one by one. Only role entrypoints are registered.
- Surface type is not activity type.
