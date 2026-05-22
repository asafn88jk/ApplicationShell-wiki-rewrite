# Semantic Jena Runtime Architecture

## Goal

Provide ApplicationShell-owned semantic validation, named graph storage, and semantic asset loading modeled after JETv3's proven Jena runtime while keeping product modules behind contracts and commands.

## Components

| Component | Responsibility |
|---|---|
| `DatasetProvider` | Supplies the active Jena dataset. |
| `DatasetTransactionTemplate` | Defines explicit read/write transaction boundaries. |
| `ShaclShapeLoader` | Loads Turtle SHACL resources from the backend classpath. |
| `ShaclValidationService` | Runs Jena SHACL validation for one or more shape graphs. |
| `SemanticValidationReportMapper` | Converts Jena reports to ApplicationShell semantic report records. |
| `SemanticValidationIssueMapper` | Converts semantic reports to platform command validation issues. |

## Runtime Rule

Backend command handlers may use SHACL validation as part of preview or apply. Apply commands reject before durable mutation when validation returns blocker issues.

## Asset Layout

- `ApplicationShell/backend/src/main/resources/semantic/**` stores vocabularies and graph model assets.
- `ApplicationShell/backend/src/main/resources/shapes/**` stores active SHACL shape graphs.
- Tests use valid and invalid fixtures under `ApplicationShell/backend/src/test/resources/semantic/fixtures/**`.
