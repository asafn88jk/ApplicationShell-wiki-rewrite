# Theme Shell Decisions

Status: Wave 1 audit skeleton. These decisions prepare future strict style checks without rewriting the frontend.

## Density naming

Shell-facing contracts use `compact` and `comfortable` density names. If a lower-level theme pack still exposes `regular`, adapters must normalize it to `comfortable` at the shell boundary before product code consumes it.

## Status region

A dedicated `status` region is deprecated for the current frontend shell. Compact status indicators belong in the Top Bar unless a future shell spec explicitly restores a separate status region.

## Primitive vocabulary

Primitive vocabulary must be centralized behind shell/theme wrappers. Product code should not import raw visual primitives directly when a shell wrapper exists.

Future strict check: fail raw primitive imports outside approved shell wrapper packages once the migration creates those wrappers.

## Wave 1 non-goals

- Do not change visual components.
- Do not add or remove dependencies.
- Do not edit `package.json`.
