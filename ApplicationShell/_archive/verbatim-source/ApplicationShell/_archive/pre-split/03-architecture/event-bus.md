# Event Bus

## Purpose

Define small frontend event bus use.

Event bus is for shell notifications between decoupled frontend parts. It is not app data storage.

## JETv3 Baseline

Current runtime has typed event bus with:

- `activity.changed`
- `selection.changed`
- `command.executed`

## Use For

- activity changed notice;
- selection changed notice;
- command executed notice;
- panel open request;
- diagnostics notice;
- toast request.

## Do Not Use For

- storing selected item;
- storing loaded data;
- replacing query invalidation;
- hidden cross-feature workflows.

## Shape

```mermaid
flowchart LR
  Producer[Producer] --> Bus[Typed event bus]
  Bus --> ConsumerA[Surface]
  Bus --> ConsumerB[Panel]
  Bus --> ConsumerC[Toast host]
```

## Rules

- Events have names and typed payloads.
- Events are small.
- Consumers may ignore events.
- If missing an event breaks saved data, wrong design.
