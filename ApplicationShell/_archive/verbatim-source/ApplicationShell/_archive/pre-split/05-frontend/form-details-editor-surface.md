# Form / Details Editor Surface

## Purpose

Render fields and details for a selected explorer node.

## Use For

- create/edit forms;
- read-only details;
- simple property editors;
- settings for selected object only.

## Secondary Selection

Supported secondary selections may include:

- field;
- validation issue;
- referenced object link.

## Commands

Typical commands:

- save/apply;
- reset;
- validate;
- delete;
- rename.

## Rules

- Form represents selected explorer node.
- Form must not become global app settings.
- Field edits may be local draft state.
- Save/apply goes through command runtime.
- Diagnostics target fields.
