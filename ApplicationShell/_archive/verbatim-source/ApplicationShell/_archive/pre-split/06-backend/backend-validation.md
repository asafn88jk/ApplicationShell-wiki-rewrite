# Backend Validation

## Purpose

Define semantic validation for commands.

Semantic means: backend understands enough of the product model to decide whether a command is allowed and what it would change.

## Validation Inputs

- command id;
- primary selection;
- secondary selection when present;
- editor payload;
- current saved data;
- node class rules;
- command contract.

## Validation Outputs

- pass/fail;
- validation issues;
- focus target;
- changed-resource prediction when useful;
- preview data when command kind is `preview`.

## Validation Issue

A validation issue should say:

- severity;
- code;
- message;
- target;
- optional fix command.

Targets map to shell surfaces:

- explorer node;
- editor surface;
- graph node/edge/handle;
- code range;
- table row/cell;
- form field;
- secondary side bar section;
- panel row.

## Rules

- Validation messages must be user-facing and specific.
- Stack traces stay in logs, not primary UI payload.
- Validation issue code must be stable enough for tests.
- Validation must not depend on frontend-only state.
- Backend may return warnings with preview or apply result.
