import assert from 'node:assert/strict'
import test from 'node:test'

import {
  auditCommandIds,
  buildCommandIdSchema,
  parseCommandInventoryMarkdown,
  parseRegistryYamlIds,
} from './validate-command-inventory.mjs'

const INVENTORY_FIXTURE = `
| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| \`commands.ibmi.vdb.open\` | shell | \`vdb.virtualDatabase\` | \`treeToolbar\`, \`commandMenu\` | \`editor\`, \`selection\` | no |
| \`commands.ibmi.metadata.import\` | job | \`ibmi.metadataImportScope\` | \`dialogPrimary\`, \`commandMenu\` | \`panel.jobs\`, \`toast\` | creates L0 import result |
| \`commands.ibmi.graph.saveLayout\` | apply | graph projection | \`graphToolbar\` | \`graphRefresh\`, \`toast\` | saves layout preferences only |
| \`not.a.command\` | shell | none | \`commandMenu\` | \`toast\` | ignored |
`

test('extracts only backticked commands.ibmi rows from markdown tables', () => {
  const rows = parseCommandInventoryMarkdown(INVENTORY_FIXTURE)
  assert.deepEqual(rows.map((row) => row.id), [
    'commands.ibmi.vdb.open',
    'commands.ibmi.metadata.import',
    'commands.ibmi.graph.saveLayout',
  ])
  assert.equal(rows.find((row) => row.id === 'commands.ibmi.vdb.open').target, 'vdb.virtualDatabase')
  assert.deepEqual(rows.find((row) => row.id === 'commands.ibmi.metadata.import').resultTargets, ['panel.jobs', 'toast'])
})

test('requires every extracted command row to use an allowed class', () => {
  assert.throws(
    () =>
      parseCommandInventoryMarkdown(`
| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| \`commands.ibmi.bad.kind\` | mutate | none | \`commandMenu\` | \`toast\` | no |
`),
    /invalid command class "mutate" for commands\.ibmi\.bad\.kind/,
  )
})

test('builds canonical command id schema without aliasing old registry ids', () => {
  const schema = buildCommandIdSchema(parseCommandInventoryMarkdown(INVENTORY_FIXTURE))
  assert.deepEqual(schema.enum, [
    'commands.ibmi.graph.saveLayout',
    'commands.ibmi.metadata.import',
    'commands.ibmi.vdb.open',
  ])
  assert.equal(schema.enum.includes('importMetadata'), false)
})

test('audits drift as missing canonical ids and extra old registry ids', () => {
  const canonicalIds = parseCommandInventoryMarkdown(INVENTORY_FIXTURE).map((row) => row.id)
  const registryIds = parseRegistryYamlIds(`
contract: leumitdb-commands
commandIds:
- id: importMetadata
  domain: metadataCatalog
- id: commands.ibmi.vdb.open
  domain: ibmiWorkbench
`)
  const drift = auditCommandIds(canonicalIds, registryIds)
  assert.deepEqual(drift.missingInRegistry, ['commands.ibmi.graph.saveLayout', 'commands.ibmi.metadata.import'])
  assert.deepEqual(drift.extraInRegistry, ['importMetadata'])
  assert.equal(drift.hasDrift, true)
})

test('canonical local registry has no drift while external legacy registry can remain evidence-only drift', () => {
  const commands = parseCommandInventoryMarkdown(INVENTORY_FIXTURE)
  const canonicalIds = commands.map((row) => row.id)
  const localRegistryIds = [...canonicalIds]
  const externalLegacyIds = ['importMetadata', 'compileVirtualDatabase']

  const localDrift = auditCommandIds(canonicalIds, localRegistryIds)
  const externalLegacyDrift = auditCommandIds(canonicalIds, externalLegacyIds)

  assert.equal(localDrift.hasDrift, false)
  assert.equal(externalLegacyDrift.hasDrift, true)
  assert.deepEqual(externalLegacyDrift.extraInRegistry, ['compileVirtualDatabase', 'importMetadata'])
})
