# Frontend / Backend Boundary

## Frontend Owns

- Presentation and interaction surfaces.
- Navigation and layout state.
- User-visible command affordances.
- Jobs/activity display.
- Review workflows and user decisions.

## Backend Owns

- Semantic context computation.
- Command validation and execution.
- Operation and job lifecycle.
- Artifact validation and reconciliation.
- Canonical state mutations.
- Adapter orchestration.

## Shared Through Contracts

- Commands.
- Operations.
- Jobs.
- Artifacts.
- Semantic context.
- Diagnostics and errors.
