# Executable Checks

- TEST-AVATICA-URL-CONTRACT-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts/avatica-url-contract
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts/avatica-url-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts/avatica-url-contract
```

Expected result: all commands exit `0`; any non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
