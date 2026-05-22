# Contract Fixtures

This directory is reserved for contract examples and validation fixtures.

## Rules

- Fixtures must be concrete valid or invalid payloads, request/response
  sequences, command cases, or expected validation outcomes.
- Name files to show intent, for example `valid-<case>.json`,
  `invalid-<case>.json`, or `<boundary>-sequence.yaml`.
- Machine-readable fixtures must parse as JSON or strict YAML.
- Invalid fixtures should make the expected failure obvious from the filename or
  nearby test note.
- Fixtures must not contain passwords, secrets, production identifiers, or
  environment-specific values.
- Do not put generated output, test build artifacts, or handwritten product code
  in this directory.
