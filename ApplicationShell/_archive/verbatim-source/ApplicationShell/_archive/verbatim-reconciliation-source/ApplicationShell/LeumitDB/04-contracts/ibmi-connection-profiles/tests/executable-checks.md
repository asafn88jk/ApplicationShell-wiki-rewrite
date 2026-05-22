# Executable Checks

- TEST-IBMI-CONNECTION-PROFILES-EXEC-001: run local contract validators for this pack before implementation packets consume it.

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles
```

Expected result: all commands exit `0`.

The artifact validator has exact DDL assertions for `persistence/connection-profiles.sql`: table name, required columns/nullability, encrypted password persistence, owner foreign key, not-blank checks, owner/name uniqueness, and no plaintext password/custom port columns. This pack should not produce a non-strict DDL finding; any future non-strict artifact finding must be listed in [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]].
