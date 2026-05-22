---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Docs And Telemetry Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/08-quality/docs-and-telemetry/spec|Docs And Telemetry Spec]].

## Requirements

- REQ-docs-generated-from-contracts: Generated docs derive from normalized contracts.
- REQ-docs-obsidian-projection: Obsidian is a projection target, not the contract source.
- REQ-telemetry-structured-first: Agent telemetry is stored as structured JSON/JSONL.
- REQ-telemetry-feedback-loop: Metrics feed lint, schema, template, and guide improvements.

## Acceptance Criteria

- AC-docs-stale-check: CI detects stale generated docs.
- AC-docs-source-links: Generated docs link to source contracts.
- AC-telemetry-schema-valid: Telemetry JSON conforms to schema.
- AC-telemetry-dashboard-generated: Metrics generator can project telemetry into Obsidian dashboards.
