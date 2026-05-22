# AI Artifact Intake Module Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/modules/ai-artifact-intake/spec|AI Artifact Intake Module Spec]].

## Requirements

- REQ-ai-artifact-validate: Incoming artifacts are validated before review.
- REQ-ai-artifact-known-editors: Only artifact types with registered editors enter review.
- REQ-ai-artifact-candidate-draft: Known artifacts produce editable candidate drafts.
- REQ-ai-artifact-accept-command: Accepting a candidate runs a normal backend command.

## Acceptance Criteria

- AC-ai-unknown-stored-not-opened: Unknown artifacts are stored but not opened.
- AC-ai-known-candidate-created: Known artifacts create editable candidate drafts.
- AC-ai-accept-normal-command: Accepting candidates dispatches normal backend commands.
- AC-ai-invalid-artifact-issues: Invalid artifacts produce validation issues.
