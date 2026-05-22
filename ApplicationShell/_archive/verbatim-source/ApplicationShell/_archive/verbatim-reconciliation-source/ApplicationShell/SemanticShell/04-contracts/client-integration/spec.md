---
id: semantic-shell.contract.client-integration
kind: contract-pack
contractKind: schema
status: draft
owner: SemanticShell
---

# Client Integration Contract

## Purpose

Define how generated or custom clients call SemanticShell read providers and command adapters with stable request ids, abort behavior, typed errors, and command-result mapping.

## Boundary

Client integration support wraps generated providers and command dispatch. It does not allow external clients to bypass backend validation or write semantic graph data directly.

## Required Behavior

- Every request carries a correlation id.
- Command adapters return platform command results.
- Transport errors map to typed client errors.
- Abort signals cancel pending requests when the runtime adapter supports cancellation.
