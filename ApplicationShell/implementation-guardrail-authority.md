---
id: docs.implementation-guardrail-authority
kind: platform
owner: ApplicationShell
status: implementation-linked
proofStatus: implementation-linked
guardrails:
- '[[guardrail.contracts-check]]'
- '[[guardrail.contract-release-gate]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Implementation Guardrail Authority

## Rule

Current implementation proof comes from deterministic checks under `implementations/leumitdb`.

## Proof surfaces

- Contract-kernel validation: [[guardrail.contracts-check]]
- Generated contract freshness: [[guardrail.generated-contracts-fresh]]
- Command handler coverage: [[guardrail.command-handler-coverage]]
- Release gate: [[guardrail.contract-release-gate]]
- Backend tests: [[guardrail.backend-maven-tests]]
- Frontend tests: [[guardrail.frontend-tests]]
- SHACL and semantic validation: [[guardrail.shacl-validation]]

## Non-authority

Old file manifests, old target branches, packet mechanics, and removed implementation roots are preserved as source material only.
