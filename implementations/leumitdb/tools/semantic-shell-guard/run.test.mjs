import assert from 'node:assert/strict'
import { mkdirSync, mkdtempSync, writeFileSync } from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { analyzeSemanticShell } from './run.mjs'

function makeRepo(files) {
  const dir = mkdtempSync(path.join(os.tmpdir(), 'semantic-shell-guard-'))
  const repo = path.join(dir, 'repo')
  mkdirSync(path.join(repo, 'backend/src/main/java'), { recursive: true })
  mkdirSync(path.join(repo, 'backend/src/main/resources/shacl'), { recursive: true })
  mkdirSync(path.join(repo, 'contracts/l0-import/schemas'), { recursive: true })
  mkdirSync(path.join(repo, 'contracts/l0-import/examples/valid'), { recursive: true })
  mkdirSync(path.join(repo, 'contracts/example'), { recursive: true })
  writeFileSync(path.join(repo, 'backend/pom.xml'), '<project></project>')
  writeFileSync(path.join(repo, 'backend/src/main/resources/shacl/semantic-shapes.ttl'), '# shapes')
  writeFileSync(path.join(repo, 'contracts/example/ok.schema.json'), '{}')
  const root = path.join(dir, 'root')
  mkdirSync(path.join(root, 'ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources'), { recursive: true })
  writeFileSync(path.join(root, 'ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md'), `
| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| \`commands.ibmi.graph.saveLayout\` | apply | graph | \`graphToolbar\` | \`toast\` | saves layout; semanticValidation: SHACL/Jena |
`)
  for (const [rel, text] of Object.entries(files)) {
    const file = path.join(repo, rel)
    mkdirSync(path.dirname(file), { recursive: true })
    writeFileSync(file, text)
  }
  return { repo, root }
}

test('rejects graph mutation handlers that use notRequired instead of required SHACL validation', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/graph/commands/BadSaveGraphLayoutCommandHandler.java': `
      package com.leumitdb.graph.commands;
      import com.leumitdb.commands.*;
      public class BadSaveGraphLayoutCommandHandler implements SemanticApplyCommandHandler<Void> {
        public String commandId() { return "commands.ibmi.graph.saveLayout"; }
        public Class<Void> payloadType() { return Void.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
      }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.match(failures.join('\n'), /must not use SemanticValidationPlan\.notRequired: commands\.ibmi\.graph\.saveLayout/)
})


test('rejects canonical surface graph mutations that use notRequired while allowing adjacent previews', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java': `
      package com.leumitdb.commands;
      import com.fasterxml.jackson.databind.JsonNode;
      import org.springframework.stereotype.Component;
      final class CanonicalSurfaceCommandHandlers {
        @Component static class SchemaOpen implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.open"; }
          public Class<JsonNode> payloadType() { return JsonNode.class; }
          public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        }
        @Component static class SchemaCreate implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
          public Class<JsonNode> payloadType() { return JsonNode.class; }
          public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        }
      }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.match(failures.join('\n'), /must not use SemanticValidationPlan\.notRequired: commands\.ibmi\.schema\.create/)
  assert.equal(failures.some((failure) => failure.includes('commands.ibmi.schema.open')), false)
})

test('allows adjacent canonical components to declare independent semantic validation plans', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java': `
      package com.leumitdb.commands;
      import com.fasterxml.jackson.databind.JsonNode;
      import org.springframework.stereotype.Component;
      final class CanonicalSurfaceCommandHandlers {
        @Component static class SchemaOpen implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.open"; }
          public Class<JsonNode> payloadType() { return JsonNode.class; }
          public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        }
        @Component static class SchemaCreate implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
          public Class<JsonNode> payloadType() { return JsonNode.class; }
          public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(); }
        }
      }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.equal(failures.some((failure) => failure.includes('commands.ibmi.schema.open')), false)
  assert.equal(failures.some((failure) => failure.includes('commands.ibmi.schema.create')), false)
})

test('rejects graph mutation notRequired even when adjacent to explicit canonical rejector', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java': `
      package com.leumitdb.commands;
      import com.fasterxml.jackson.databind.JsonNode;
      import org.springframework.stereotype.Component;
      final class CanonicalSurfaceCommandHandlers {
        abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {}
        @Component static class SchemaSetColor extends ExplicitlyRejected {
          SchemaSetColor() { super("commands.ibmi.schema.setColor", "not available yet"); }
        }
        @Component static class SchemaCreate implements SemanticApplyCommandHandler<JsonNode> {
          public String commandId() { return "commands.ibmi.schema.create"; }
          public Class<JsonNode> payloadType() { return JsonNode.class; }
          public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        }
      }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.match(failures.join('\n'), /must not use SemanticValidationPlan\.notRequired: commands\.ibmi\.schema\.create/)
})

test('allows non-canonical runtime side-effect handlers to opt out of SHACL', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/ibmi/runtime/commands/ConnectConnectionProfileCommandHandler.java': `
      package com.leumitdb.ibmi.runtime.commands;
      import com.leumitdb.commands.*;
      public class ConnectConnectionProfileCommandHandler implements SemanticApplyCommandHandler<Void> {
        public String commandId() { return "connectConnectionProfile"; }
        public Class<Void> payloadType() { return Void.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
      }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.equal(failures.some((failure) => failure.includes('connectConnectionProfile')), false)
})

test('rejects SQL command handlers that can return validation-only preview sentinels', () => {
  const { repo, root } = makeRepo({
    'backend/src/main/java/com/leumitdb/sqlview/commands/BadSqlPreviewCommandHandler.java': `
      package com.leumitdb.sqlview.commands;
      class BadSqlPreviewCommandHandler {
        String preview() { return "validated-not-executed"; }
        Object handle(Payload p, SqlViewService sqlViewService) { return sqlViewService.preview(p.sql(), null); }
      }
      interface Payload { String sql(); }
      interface SqlViewService { Object preview(String sql, Integer maxRows); }
    `,
  })

  const failures = analyzeSemanticShell(repo, { root })
  assert.match(failures.join('\n'), /SQL command path must not return validated-not-executed/)
  assert.match(failures.join('\n'), /must execute through database-scoped runtime preview/)
})
