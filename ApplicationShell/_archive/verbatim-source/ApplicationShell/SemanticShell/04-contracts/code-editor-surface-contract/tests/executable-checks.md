# Executable Checks

- TEST-CODE-EDITOR-SURFACE-CONTRACT-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract
```

Expected result: all commands exit `0`; any non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
