import assert from 'node:assert/strict'
import test from 'node:test'

import { validateModelDialectObject } from './model-dialect.mjs'

test('model dialect accepts known extension keywords and rejects unknown x-model keys', () => {
  assert.deepEqual(validateModelDialectObject({ 'x-model-forbiddenProperties': ['password'] }), [])
  const findings = validateModelDialectObject({ nested: { 'x-model-surprise': true } })
  assert.equal(findings.length, 1)
  assert.match(findings[0].message, /Unknown model dialect keyword/)
})
