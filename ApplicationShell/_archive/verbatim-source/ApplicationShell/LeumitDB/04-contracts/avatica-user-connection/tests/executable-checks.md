# Executable Checks

- TEST-AVATICA-USER-CONNECTION-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection
```

Expected result: all commands exit `0`; any non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
