# AI Artifact Intake Module Tests

Required test scenarios for [[ApplicationShell/modules/ai-artifact-intake/spec|AI Artifact Intake Module Spec]].

- TEST-ai-unknown-artifact-stored: Unknown artifacts are stored but not opened.
- TEST-ai-known-artifact-candidate: Known artifacts create editable candidate drafts.
- TEST-ai-accept-dispatches-command: Accepting candidates dispatches normal backend commands.
- TEST-ai-invalid-artifact-issues: Invalid artifacts produce validation issues.
