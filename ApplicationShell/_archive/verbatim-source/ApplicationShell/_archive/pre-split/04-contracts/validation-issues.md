# Validation Issues

## Purpose

Define common shape of backend validation messages.

## Issue Fields

Each issue has:

- severity: info, warning, error;
- code;
- message;
- target;
- optional fix command id.

## Target Types

Initial target types:

- explorer node;
- editor surface;
- graph node;
- graph edge;
- graph handle;
- code range;
- table row;
- table cell;
- form field;
- command;
- panel row.

## Rules

- Target must focus the relevant place.
- Error blocks apply.
- Warning may allow apply if command contract allows it.
- Info explains without blocking.
