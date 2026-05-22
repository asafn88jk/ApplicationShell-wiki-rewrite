# Code Editor Surface

## Purpose

Render and edit text/code for a selected explorer node.

## Use For

- query text;
- expression text;
- configuration text;
- generated/read-only text when useful.

## Secondary Selection

Supported secondary selections may include:

- text range;
- diagnostic;
- symbol;
- completion target.

## Commands

Typical commands:

- validate;
- format;
- preview/run;
- save/apply;
- open diagnostic target.

## Rules

- Editor document belongs to selected explorer node.
- Unsaved text may live as local draft state.
- Save/apply goes through command runtime.
- Diagnostics target code ranges.
