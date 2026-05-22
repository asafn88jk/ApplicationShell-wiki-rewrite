-- Lane E no-mock smoke query.
-- Fixture class: smoke path fixture, not a contract example.
-- Readiness matrix: ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19.md
-- Connect through Avatica with virtualDatabaseId=claims-prod and connectionProfileName=PROD.
-- The selected IBM i profile belongs to the authenticated LeumitDB user.

SELECT CLAIM_ID, STATUS, AMOUNT
FROM BILLING.CLAIMS
WHERE CLAIM_ID = 1001
FETCH FIRST 5 ROWS ONLY;
