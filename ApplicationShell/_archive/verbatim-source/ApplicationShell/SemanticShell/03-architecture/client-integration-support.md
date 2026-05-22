# Client Integration Support Architecture

## Goal

Expose SemanticShell read providers and command adapters to generated or custom clients without allowing direct semantic graph mutation.

## Adapter Contract

A client command adapter declares:

- adapter id
- command id
- request model id
- result model id
- correlation id requirement
- abort support
- typed error codes

## Runtime Behavior

Clients call adapters with a request payload and correlation id. The adapter dispatches to the backend command runtime and returns the platform command result. Transport failures, cancellation, validation rejection, and backend diagnostics map to typed client errors.

## Security Boundary

Client integration inherits the host product session and server-side permission checks. Client adapters do not own authorization decisions and do not bypass command validation.
