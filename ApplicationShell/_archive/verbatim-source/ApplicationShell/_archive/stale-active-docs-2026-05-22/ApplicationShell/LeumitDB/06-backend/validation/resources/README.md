---
id: leumitdb-backend-validation-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/validation/spec]].

## Local resources

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/validation/resources/fixtures/invalid-virtual-database.json]] | Invalid virtual database fixture with expected focusable issue. |
| [[ApplicationShell/LeumitDB/06-backend/validation/resources/checks/no-mock-validation-checks.json]] | No-mock and fixture-backed validation checks. |

## Shared resources used

- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md]]
- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/fixtures/validation-report-mapping.json]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/validation/LeumitDbValidationService.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/validation/ValidationScopeLoader.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/validation/ProductRuleValidator.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/validation/LeumitValidationIssueMapper.java`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/validation/LeumitDbValidationServiceTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/validation/ProductRuleValidatorTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/validation/LeumitValidationIssueMapperTest.java`
