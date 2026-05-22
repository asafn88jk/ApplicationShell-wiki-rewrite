# Executable Checks

- TEST-USERS-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts/users
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts/users
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts/users
```

Expected result: all commands exit `0`.

The artifact validator has exact DDL assertions for `persistence/users.sql`: table name, required columns/nullability, username uniqueness, password-hash checks, and the case-insensitive username unique index. This pack should not produce a non-strict DDL finding; any future non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
