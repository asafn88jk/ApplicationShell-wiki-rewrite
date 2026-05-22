# Command Contract

## Purpose

Define what each command must declare before UI can show it.

## Command Declaration

Each command declares:

- id;
- label;
- icon name when used;
- kind: `preview` or `apply`;
- target node kinds;
- optional secondary selection kinds;
- allowed sources: explorer context menu, editor toolbar;
- request payload shape;
- validation target rules;
- result targets;
- changed-resource kinds when applied;
- confirmation requirement when destructive.

## Rules

- Same command id appears in explorer context menu and editor toolbar when command belongs to primary node.
- Destructive commands require explicit confirmation.
- Commands are disabled with reason when primary/secondary selection is invalid.
- UI cannot invent commands outside declaration.
