---
id: platform.contract-kernel.resource.model-contract-dialect
kind: spec-resource
status: draft
parent: platform.contract-kernel
---

# Model Contract Dialect

Authored model contracts are JSONC files under `contracts/**`. They use a constrained JSON Schema-compatible `shape` object plus AppShell contract metadata.

## Required Top-Level Fields

Every model contract requires:

- `id`: stable contract id
- `kind`: `modelContract`
- `status`: `draft`, `active`, or `retired`
- `modelKind`: `object`, `enum`, or `union`
- `identity`: object containing the stable identity field when `modelKind` is `object`
- `shape`: validation shape
- `sourceSpecs`: spec resource paths that authorize the DTO

## Allowed Shape Keywords

The v1 dialect allows these JSON Schema-compatible keywords:

- `type`
- `additionalProperties`
- `required`
- `properties`
- `$defs`
- `$ref`
- `items`
- `enum`
- `const`
- `pattern`
- `format`
- `minLength`
- `minimum`
- `minItems`

## AppShell Validation Extensions

The v1 dialect adds these project-specific keywords:

- `forbiddenProperties`: list of property names rejected anywhere they appear in an object instance unless the containing shape explicitly declares them in `properties`
- `requiresWhen`: conditional requirement list expressed as `{ "field": "...", "equals": ..., "required": [...] }`
- `uniqueBy`: array item uniqueness rule expressed as a list of field paths
- `noNameCollisionWithin`: array-level uniqueness rule for schema/object namespaces

These extensions must be implemented by the contract validator before a contract using them is considered executable.

## Non-Goals

Model contracts do not declare Java classes, React components, SQL execution behavior, or command handlers.
