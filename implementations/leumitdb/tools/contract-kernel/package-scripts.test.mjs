import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import test from 'node:test'

const pkg = JSON.parse(await readFile('package.json', 'utf8'))
const scripts = pkg.scripts

test('contract status scripts are present and release gate is not inside contracts:check', () => {
  for (const name of ['contracts:inventory', 'contracts:guardrails', 'contracts:release-gate', 'contracts:check']) {
    assert.equal(typeof scripts[name], 'string', `${name} missing`)
  }
  assert.match(scripts['contracts:check'], /contracts:inventory/)
  assert.match(scripts['contracts:check'], /contracts:guardrails/)
  assert.doesNotMatch(scripts['contracts:check'], /contracts:release-gate/)
})

test('contract scripts do not contain direct recursive cycles', () => {
  for (const [name, command] of Object.entries(scripts).filter(([name]) => name.startsWith('contracts:'))) {
    assert.doesNotMatch(command, new RegExp(`pnpm run ${name}(\\s|$)`), `${name} calls itself`)
  }
})
