# Command Flow

## Purpose

Define how a user or system intent becomes executable work.

## Draft Flow

```text
User/system chooses command
→ shell gathers semantic context
→ backend validates command availability
→ command is invoked
→ backend creates operation
→ operation completes with result, error, or diagnostics
→ shell displays result, progress, or failure
```

## Open Questions

- Which commands are globally available versus context-specific?
- How much command availability is computed frontend-side versus backend-side?
- What command results need panel output?
