---
id: leumitdb-backend-semantic-jena-service-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec]].

## Local resources

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-virtual-database.shacl.ttl]] | Virtual database and schema SHACL rules. |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-sql-object.shacl.ttl]] | SQL object SHACL rules. |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-field.shacl.ttl]] | Field mapping SHACL rules. |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-relationship.shacl.ttl]] | Relationship SHACL rules. |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-proposal.shacl.ttl]] | Proposal SHACL rules. |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/fixtures/validation-report-mapping.json]] | Report-entry to validation issue mapping fixture. |

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/jena/LeumitDbDatasetFactory.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/jena/LeumitGraphVocabulary.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/jena/LeumitGraphProjector.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/jena/LeumitShaclShapeLoader.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/jena/LeumitSemanticService.java`
- `ApplicationShell/backend/src/main/resources/leumitdb/shapes/*.shacl.ttl`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/jena/LeumitShaclShapeLoaderTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/jena/LeumitSemanticServiceTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/validation/LeumitValidationIssueMapperTest.java`
