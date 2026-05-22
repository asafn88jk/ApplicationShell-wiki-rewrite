# Gauge Spec Editor Future Design

## Profile name

`gauge-spec`

## Recommendation

Start Gauge with a **lightweight Lezer grammar**, not plain Markdown and not a loose regex tokenizer.

Gauge files are Markdown-like, but they have domain semantics:

- spec heading;
- scenario heading;
- steps;
- tags;
- dynamic parameters;
- tables;
- concepts;
- step implementation resolution.

## Minimum grammar nodes

```text
Spec
SpecHeading
ScenarioHeading
TagLine
Step
DynamicParameter
Table
ConceptCall
Comment
```

## Backend services

Required endpoint:

```text
GET /api/automation/gauge/context
```

Returns:

```ts
type GaugeAuthoringContext = {
  projectId: string
  knownSteps: GaugeStepDefinition[]
  concepts: GaugeConcept[]
  tags: string[]
  runners: GaugeRunnerCapability[]
}
```

Validation endpoint:

```text
POST /api/automation/gauge/specs/{specId}/validate
```

Returns:

- unresolved steps;
- duplicate scenario names;
- invalid tables;
- broken concept refs;
- runner/language mismatch;
- tags unknown or deprecated.

## Editor features

- completion for known steps;
- completion for tags;
- hover over step implementation;
- go-to implementation;
- fold by scenario;
- diagnostics for unresolved steps;
- snippets for scenario/table;
- run scenario command;
- test result gutter markers.

## Phase boundary

Phase 1 Gauge editor is a spec authoring surface only. It does not execute tests directly from the browser; it calls backend automation endpoints.

## Tests

- parse spec heading;
- fold scenarios;
- complete known step;
- unresolved step diagnostic;
- table parse fixture;
- tag completion;
- run scenario action disabled without backend capability.
