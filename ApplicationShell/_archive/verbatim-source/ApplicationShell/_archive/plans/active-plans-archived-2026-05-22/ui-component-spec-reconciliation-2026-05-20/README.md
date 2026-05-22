# UI Component Specification Reconciliation — 2026-05-20

Purpose: make `IR-SPEC-03B Complete UI component specification` binding and apply it to every active frontend note under SemanticShell and LeumitDB.

Scope:

- Included: `ApplicationShell/SemanticShell/05-frontend/**/*.md` and `ApplicationShell/LeumitDB/05-frontend/**/*.md` excluding `resources/`.
- Excluded: archived notes under `_archive/` and curated resource/background notes under `resources/`.
- Outcome: every included note either has a complete rendered-component specification or explicitly declares support-spec non-applicability with links to consuming rendered components.

Binding standard:

- [[ApplicationShell/spec-system]] `IR-SPEC-03B Complete UI component specification`.
- [[ApplicationShell/templates/ui-component-spec-template]].

Validator:

```bash
python3 ApplicationShell/tools/validate-ui-component-specs.py --max-errors 200
```

Execution packets:

- [[ApplicationShell/plans/ui-component-spec-reconciliation-2026-05-20/remediation-packets/ux-rpk-001-semanticshell-components]]
- [[ApplicationShell/plans/ui-component-spec-reconciliation-2026-05-20/remediation-packets/ux-rpk-002-semanticshell-surfaces-support]]
- [[ApplicationShell/plans/ui-component-spec-reconciliation-2026-05-20/remediation-packets/ux-rpk-003-leumitdb-activity-trees]]
- [[ApplicationShell/plans/ui-component-spec-reconciliation-2026-05-20/remediation-packets/ux-rpk-004-leumitdb-forms-bindings-admin]]
- [[ApplicationShell/plans/ui-component-spec-reconciliation-2026-05-20/remediation-packets/ux-rpk-005-validation-review]]
