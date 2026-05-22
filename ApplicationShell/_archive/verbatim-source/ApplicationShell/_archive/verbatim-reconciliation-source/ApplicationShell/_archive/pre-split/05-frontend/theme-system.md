# Theme System

## Purpose

Define central theme handling.

## Model

Theme is shell-level state and styling, not contribution-local styling.

Initial settings:

- color mode: light, dark, system;
- density if accepted later.

## Rules

- One central theme provider.
- Theme settings live in one settings modal.
- Contributions do not define their own theme systems.
- Shared UI primitives consume central theme styles.
- Product surfaces may use approved variants, not local theme tokens.
