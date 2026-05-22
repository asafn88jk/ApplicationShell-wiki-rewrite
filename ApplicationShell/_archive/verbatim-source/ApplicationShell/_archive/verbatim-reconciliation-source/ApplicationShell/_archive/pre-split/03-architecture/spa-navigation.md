# SPA Navigation

## Purpose

Define navigation model.

## Decision

ApplicationShell is a single-page workbench.

The browser URL enters the app. Inside the app, shell state drives navigation.

```text
/app
  → AppShell
  → shell store
  → active activity
  → explorer selection
  → editor surface
```

## Rules

- No workbench URL router in core v1.
- No URL search params for activity or selection in core v1.
- Explorer selection drives editor area.
- Shell store drives in-app navigation.
- Deep links are deferred.
