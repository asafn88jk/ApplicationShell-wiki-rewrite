# Executable Checks

- TEST-NODE-CLASSES-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts/node-classes
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts/node-classes
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts/node-classes
```

Expected result: all commands exit `0`; any non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
