# ADR-0001: Reader-Workflow Spec Structure

## Status

Accepted

## Context

Earlier spec work introduced contracts before the user/system flows were sufficiently defined. This caused premature DTO design and product-specific leakage into platform specs.

## Decision

ApplicationShell specs are organized by reader workflow:

```text
01-product
02-flows
03-architecture
04-contracts
05-frontend
06-backend
07-adapters
08-quality
09-decisions
```

Flows precede architecture and contracts. Contracts may only encode behavior already justified by flows and state models.

## Consequences

- Readers encounter intent and behavior before interfaces.
- DTO-first guessing is discouraged.
- Product-specific work must be kept outside the core shell specs.
