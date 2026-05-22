import assert from 'node:assert/strict'
import { mkdirSync, mkdtempSync, writeFileSync } from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import test from 'node:test'

import {
  analyzeCommandHandlerCoverage,
  parseExplicitRejectorIdsFromJava,
} from './validate-command-handler-coverage.mjs'

test('parses one-line and multi-line ExplicitlyRejected canonical rejectors', () => {
  const ids = parseExplicitRejectorIdsFromJava(`
    @Component static class One extends ExplicitlyRejected { One() { super("commands.ibmi.one"); } }
    @Component static class Two extends ExplicitlyRejected {
      Two() { super("commands.ibmi.two", "not available yet"); }
    }
  `).map((entry) => entry.id)

  assert.deepEqual(ids, ['commands.ibmi.one', 'commands.ibmi.two'])
})

function makeRepo({
  extraCanonicalRegistryIds = [],
  extraFrontendEntries = '',
  extraInventoryRows = '',
  extraRegistryIds = [],
  extraLocalRegistryIds = [],
  extraJavaFiles = {},
  rejectorText,
}) {
  const repo = mkdtempSync(path.join(os.tmpdir(), 'handler-coverage-'))
  mkdirSync(path.join(repo, 'frontend/src/clients/leumitdb/app'), { recursive: true })
  mkdirSync(path.join(repo, 'backend/src/main/java/com/leumitdb/commands'), { recursive: true })
  mkdirSync(path.join(repo, 'contracts'), { recursive: true })
  const inventoryPath = path.join(repo, 'inventory.md')
  writeFileSync(path.join(repo, 'frontend/src/clients/leumitdb/app/commandRuntime.ts'), `
    export const x = {
      'commands.ibmi.schema.setColor': { label: 'Set color' },
      ${extraFrontendEntries}
    }
  `)
  writeFileSync(inventoryPath, `
| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| \`commands.ibmi.schema.setColor\` | apply | schema | \`commandMenu\` | \`toast\` | semanticValidation: SHACL/Jena |
${extraInventoryRows}
`)
  writeFileSync(path.join(repo, 'backend/src/main/java/com/leumitdb/commands/CommandContractRegistry.java'), `
    class CommandContractRegistry {
      static final Set<String> CANONICAL_COMMAND_IDS = Set.of(
        "commands.ibmi.schema.setColor",
        ${[...extraCanonicalRegistryIds, ...extraRegistryIds].map((id) => `"${id}"`).join(', ')}
      );
      static final Set<String> LOCAL_COMMAND_IDS = Set.of(
        ${extraLocalRegistryIds.map((id) => `"${id}"`).join(', ')}
      );
      String[] ids = {};
    }
  `)
  writeFileSync(path.join(repo, 'backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java'), rejectorText)
  for (const [rel, text] of Object.entries(extraJavaFiles)) {
    const file = path.join(repo, rel)
    mkdirSync(path.dirname(file), { recursive: true })
    writeFileSync(file, text)
  }
  return { repo, inventoryPath }
}

test('counts explicit canonical rejectors and accepts them as covered handlers', () => {
  const { repo, inventoryPath } = makeRepo({
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
      }
    `,
  })

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.deepEqual(result.failures, [])
  assert.equal(result.explicitRejectorCount, 1)
  assert.deepEqual(result.explicitRejectorIds, ['commands.ibmi.schema.setColor'])
})

test('fails when no explicit canonical rejectors are countable', () => {
  const { repo, inventoryPath } = makeRepo({
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        class SchemaSetColor implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.setColor"; }
        }
      }
    `,
  })

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.match(result.failures.join('\n'), /No explicit canonical rejectors were found/)
})

test('fails when frontend canonical command is absent from inventory even if registered and handled locally', () => {
  const { repo, inventoryPath } = makeRepo({
    extraFrontendEntries: `'commands.ibmi.localOnly': { label: 'Local only' },`,
    extraLocalRegistryIds: ['commands.ibmi.localOnly'],
    extraJavaFiles: {
      'backend/src/main/java/com/leumitdb/commands/LocalOnlyCommandHandler.java': `
        package com.leumitdb.commands;
        final class LocalOnlyCommandHandler implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.localOnly"; }
        }
      `,
    },
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
      }
    `,
  })

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.match(result.failures.join('\n'), /Frontend canonical command is absent from command inventory: commands\.ibmi\.localOnly/)
})

test('fails when backend handler id is declared more than once', () => {
  const { repo, inventoryPath } = makeRepo({
    extraInventoryRows: '| `commands.ibmi.schema.create` | apply | schema | `commandMenu` | `toast` | semanticValidation: SHACL/Jena |',
    extraRegistryIds: ['commands.ibmi.schema.create'],
    extraJavaFiles: {
      'backend/src/main/java/com/leumitdb/commands/DuplicateSchemaCreateCommandHandlers.java': `
        package com.leumitdb.commands;
        final class FirstSchemaCreateCommandHandler implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
        }
        final class SecondSchemaCreateCommandHandler implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
        }
      `,
    },
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
      }
    `,
  })

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.match(result.failures.join('\n'), /Backend command handler id is declared more than once: commands\.ibmi\.schema\.create/)
})

test('fails when a guarded inventory command is neither frontend-registered nor explicitly disabled', () => {
  const { repo, inventoryPath } = makeRepo({
    extraInventoryRows: '| `commands.ibmi.schema.create` | apply | schema | `editorToolbar`, `commandMenu` | `toast` | semanticValidation: SHACL/Jena |',
    extraRegistryIds: ['commands.ibmi.schema.create'],
    extraJavaFiles: {
      'backend/src/main/java/com/leumitdb/commands/SchemaCreateCommandHandler.java': `
        package com.leumitdb.commands;
        final class SchemaCreateCommandHandler implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
        }
      `,
    },
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
      }
    `,
  })

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.match(result.failures.join('\n'), /Frontend command with guarded invocation source is neither registered nor explicitly disabled: commands\.ibmi\.schema\.create/)
})

test('accepts guarded inventory commands when frontend reachability exception is complete', () => {
  const { repo, inventoryPath } = makeRepo({
    extraInventoryRows: '| `commands.ibmi.schema.create` | apply | schema | `editorToolbar`, `commandMenu` | `toast` | semanticValidation: SHACL/Jena |',
    extraRegistryIds: ['commands.ibmi.schema.create'],
    extraJavaFiles: {
      'backend/src/main/java/com/leumitdb/commands/SchemaCreateCommandHandler.java': `
        package com.leumitdb.commands;
        final class SchemaCreateCommandHandler implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
        }
      `,
    },
    rejectorText: `
      package com.leumitdb.commands;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
      }
    `,
  })
  mkdirSync(path.join(repo, 'contracts/commands'), { recursive: true })
  writeFileSync(path.join(repo, 'contracts/commands/frontend-reachability-exceptions.json'), JSON.stringify({
    exceptions: [{
      commandId: 'commands.ibmi.schema.create',
      sources: ['editorToolbar', 'commandMenu'],
      reason: 'Schema creation UI contribution is intentionally unavailable in this fixture.',
      disabledReason: 'Command is inactive for this fixture.',
    }],
  }))

  const result = analyzeCommandHandlerCoverage(repo, { inventoryPath })
  assert.deepEqual(result.failures, [])
  assert.equal(result.frontendReachabilityExceptionCount, 1)
})
