#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const DEFAULT_REPO = process.cwd();
const ALLOWED_NOT_REQUIRED_COMMAND_PATTERNS = [
  /^(login|logout)$/,
  /^(connectConnectionProfile|disconnectConnectionProfile|testConnectionProfile)$/,
  /^commands\.ibmi\.auth\./,
  /^commands\.ibmi\.connection\.(connect|disconnect|test)$/,
  /^startAvaticaServer$/,
  /^stopAvaticaServer$/,
];
const GRAPH_MUTATION_COMMAND_PATTERNS = [
  /^commands\.ibmi\.column\.updateMapping$/,
  /^commands\.ibmi\.graph\.(autoArrange|autoArrangeSchema|resetLayout|saveLayout)$/,
  /^commands\.ibmi\.metadata\.import$/,
  /^commands\.ibmi\.relationship\.(create|delete|update)$/,
  /^commands\.ibmi\.schema\.(create|delete|rename|setColor)$/,
  /^commands\.ibmi\.sqlView\.(create|delete|rename|save)$/,
  /^commands\.ibmi\.vdb\.(activateSnapshot|compileSnapshot|create|delete|publish|rename|saveState)$/,
];

function read(rel, base) {
  return fs.readFileSync(path.join(base, rel), 'utf8');
}

function exists(rel, base) {
  return fs.existsSync(path.join(base, rel));
}

function walkFiles(dir, predicate, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walkFiles(full, predicate, out);
    else if (entry.isFile() && predicate(full)) out.push(full);
  }
  return out;
}

function hasForbiddenPropertyName(text, name) {
  const escaped = name.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  return new RegExp(`"${escaped}"\\s*:`).test(text) || new RegExp(`\\b${escaped}\\s*[,(;=]`).test(text);
}

function addFailure(failures, message) {
  failures.push(message);
}

function parseCommandIds(text) {
  const ids = new Set();
  for (const match of text.matchAll(/commandId\s*\(\s*\)\s*\{\s*return\s+"([^"]+)"\s*;/g)) ids.add(match[1]);
  for (const match of text.matchAll(/super\("(commands\.ibmi\.[^"]+)"/g)) ids.add(match[1]);
  return [...ids].sort();
}

function isExplicitRejector(rel, text) {
  return rel.endsWith('CanonicalSurfaceCommandHandlers.java') && /extends\s+ExplicitlyRejected\b/.test(text);
}

function isCanonicalSurfacePreviewOrRejector(rel, text, commandId) {
  return rel.endsWith('CanonicalSurfaceCommandHandlers.java') &&
    !requiresGraphSemanticValidation(commandId) &&
    (/extends\s+Preview\b/.test(text) || /implements\s+SemanticApplyCommandHandler\s*</.test(text) || isExplicitRejector(rel, text));
}

function isAllowedNotRequired(commandId, rel, text) {
  if (isExplicitRejector(rel, text)) return true;
  if (isCanonicalSurfacePreviewOrRejector(rel, text, commandId)) return true;
  return ALLOWED_NOT_REQUIRED_COMMAND_PATTERNS.some((pattern) => pattern.test(commandId));
}

function requiresGraphSemanticValidation(commandId) {
  return GRAPH_MUTATION_COMMAND_PATTERNS.some((pattern) => pattern.test(commandId));
}


function commandValidationBlocks(text) {
  const componentStarts = [...text.matchAll(/^\s*@Component\b/gm)].map((match) => match.index);
  if (componentStarts.length === 0) return [text];
  const blocks = [];
  for (const [index, start] of componentStarts.entries()) {
    const end = componentStarts[index + 1] ?? text.length;
    blocks.push(text.slice(start, end));
  }
  return blocks;
}

function validateCommandSemanticPlans({ failures, javaFiles, repo }) {
  for (const file of javaFiles) {
    const rel = path.relative(repo, file).replaceAll(path.sep, '/');
    const text = fs.readFileSync(file, 'utf8');
    if (!/SemanticApplyCommandHandler\s*</.test(text)) continue;

    for (const block of commandValidationBlocks(text)) {
      const commandIds = parseCommandIds(block);
      if (commandIds.length === 0) continue;
      const usesNotRequired = /SemanticValidationPlan\.notRequired\s*\(/.test(block);
      const usesRequiredPlan = /SemanticValidationPlan\.required\s*\(|\.plan\s*\(\s*\)/.test(block) ||
        (rel.endsWith('CanonicalSurfaceCommandHandlers.java') && /extends\s+VdbMutation\b/.test(block)) ||
        (rel.endsWith('SqlViewApplyCommandHandlers.java') && /extends\s+Base\b/.test(block));

      for (const commandId of commandIds) {
        if (usesNotRequired && !isAllowedNotRequired(commandId, rel, block)) {
          addFailure(failures, `Command handler uses SemanticValidationPlan.notRequired without an explicit allowlist/rejector exemption: ${commandId} (${rel})`);
        }
        if (requiresGraphSemanticValidation(commandId)) {
          if (usesNotRequired && !isAllowedNotRequired(commandId, rel, block)) {
            addFailure(failures, `Graph/canonical mutation command must not use SemanticValidationPlan.notRequired: ${commandId} (${rel})`);
          }
          if (!usesRequiredPlan && !isExplicitRejector(rel, block)) {
            addFailure(failures, `Graph/canonical mutation command must declare required SHACL/Jena semantic validation: ${commandId} (${rel})`);
          }
        }
      }
    }
  }
}

function validateSqlPreviewCommandPath({ failures, javaFiles, repo }) {
  for (const file of javaFiles) {
    const rel = path.relative(repo, file).replaceAll(path.sep, '/');
    if (!rel.includes('/commands/')) continue;
    const text = fs.readFileSync(file, 'utf8');
    if (/validated-not-executed/.test(text)) {
      addFailure(failures, `SQL command path must not return validated-not-executed preview sentinels: ${rel}`);
    }
    if (/sqlViewService\.preview\s*\(\s*(p|payload)\.sql\s*\(/.test(text)) {
      addFailure(failures, `SQL preview command path must execute through database-scoped runtime preview, not validation-only preview(sql): ${rel}`);
    }
  }
}

export function analyzeSemanticShell(repo = DEFAULT_REPO, options = {}) {
  const root = options.root ?? path.resolve(repo, '..', '..');
  const failures = [];
  const fail = (message) => addFailure(failures, message);

  const pom = read('backend/pom.xml', repo);
  for (const banned of [
    '<artifactId>h2</artifactId>',
    '<artifactId>flyway-core</artifactId>',
    '<artifactId>spring-boot-starter-data-jpa</artifactId>',
  ]) {
    if (pom.includes(banned)) {
      fail(`Banned relational dependency still present in backend/pom.xml: ${banned}`);
    }
  }

  const javaFiles = walkFiles(path.join(repo, 'backend/src/main/java'), (full) => full.endsWith('.java'));

  for (const file of javaFiles) {
    const rel = path.relative(repo, file).replaceAll(path.sep, '/');
    const text = fs.readFileSync(file, 'utf8');
    const adapterAllowed = rel.includes('/ibmi/jdbc/') || rel.includes('/ibmi/query/') || rel.includes('/calcite/runtime/');
    if (!adapterAllowed && /org\.springframework\.jdbc|jakarta\.persistence|org\.springframework\.data\.jpa/.test(text)) {
      fail(`Relational canonical-state import outside adapter boundary: ${rel}`);
    }
    if (/payloadJson|PAYLOAD/.test(text)) {
      fail(`Semantic store must persist first-class RDF triples, not opaque JSON payload literals: ${rel}`);
    }
    const commandHandler = /implements\s+LeumitDbCommandHandler\s*</.test(text);
    if (commandHandler && !/implements\s+SemanticApplyCommandHandler\s*</.test(text)) {
      fail(`Command handler lacks SemanticApplyCommandHandler contract: ${rel}`);
    }

    const isCommandIngress = rel === 'backend/src/main/java/com/leumitdb/commands/CommandController.java';
    const mutatingRest = /@(PostMapping|PutMapping|PatchMapping|DeleteMapping)\b|@RequestMapping\s*\([^)]*method\s*=\s*RequestMethod\.(POST|PUT|PATCH|DELETE)/.test(text);
    if (mutatingRest && !isCommandIngress) {
      fail(`Mutating REST endpoint outside command runtime is forbidden: ${rel}`);
    }
  }

  validateCommandSemanticPlans({ failures, javaFiles, repo });
  validateSqlPreviewCommandPath({ failures, javaFiles, repo });

  const inventoryRel = 'ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md';
  if (exists(inventoryRel, root)) {
    const inventory = read(inventoryRel, root);
    const rows = inventory.split('\n').filter((line) => /^\| `commands\./.test(line));
    for (const row of rows) {
      const cells = row.split('|').map((cell) => cell.trim());
      const id = cells[1]?.replaceAll('`', '');
      const kind = cells[2];
      const semantics = row.includes('semanticValidation') || row.includes('SHACL') || row.includes('Jena');
      if ((kind === 'apply' || kind === 'operation' || kind === 'job') && !semantics) {
        fail(`Command inventory row lacks explicit semanticValidation/SHACL/Jena declaration: ${id}`);
      }
    }
  } else {
    fail(`Missing command inventory: ${inventoryRel}`);
  }

  const shapeDir = path.join(repo, 'backend/src/main/resources/shacl');
  if (!fs.existsSync(shapeDir) || fs.readdirSync(shapeDir).filter((name) => name.endsWith('.ttl')).length === 0) {
    fail('No SHACL .ttl resources found under backend/src/main/resources/shacl');
  }

  const publicL0ForbiddenFields = [
    'ddsType',
    'nativeType',
    'recordFormat',
    'recordFormatName',
    'rawSample',
    'decodedSample',
    'bidiStringType',
    'libraryList',
    'jdbcNamingMode',
  ];

  for (const rel of [
    'contracts/l0-import/schemas',
    'contracts/l0-import/examples/valid',
  ]) {
    for (const file of walkFiles(path.join(repo, rel), (full) => full.endsWith('.json'))) {
      const fileRel = path.relative(repo, file).replaceAll(path.sep, '/');
      const text = fs.readFileSync(file, 'utf8');
      for (const field of publicL0ForbiddenFields) {
        if (hasForbiddenPropertyName(text, field)) {
          fail(`Public SQL-visible L0 contract exposes forbidden native/DDS/sample field "${field}": ${fileRel}`);
        }
      }
    }
  }

  for (const file of javaFiles) {
    const rel = path.relative(repo, file).replaceAll(path.sep, '/');
    const isPublicDtoSurface =
      rel.includes('/api/') ||
      rel.includes('/access/dto/') ||
      rel.includes('/ibmi/profile/dto/') ||
      rel.includes('/commands/');
    const isDiagnosticsOrProbe = rel.includes('/diagnostic') || rel.includes('/probe') || rel.includes('/metadata/type/');
    if (!isPublicDtoSurface || isDiagnosticsOrProbe) continue;
    const text = fs.readFileSync(file, 'utf8');
    for (const field of publicL0ForbiddenFields) {
      if (hasForbiddenPropertyName(text, field)) {
        fail(`Public backend DTO surface exposes forbidden native/DDS/sample field "${field}": ${rel}`);
      }
    }
  }

  const forbiddenProfileFields = ['port', 'libraryList', 'jdbcNamingMode', 'ccsid', 'bidi', 'pool', 'timeout'];
  for (const file of walkFiles(path.join(repo, 'contracts'), (full) => /\.schema\.json$/.test(full))) {
    const fileRel = path.relative(repo, file).replaceAll(path.sep, '/');
    if (fileRel.startsWith('contracts/avatica-runtime/')) continue;
    const text = fs.readFileSync(file, 'utf8');
    for (const field of forbiddenProfileFields) {
      if (hasForbiddenPropertyName(text, field)) {
        fail(`Contract schema exposes forbidden user-facing connection profile runtime/policy field "${field}": ${fileRel}`);
      }
    }
  }

  for (const file of javaFiles) {
    const rel = path.relative(repo, file).replaceAll(path.sep, '/');
    if (!rel.includes('/avatica/')) continue;
    const text = fs.readFileSync(file, 'utf8');
    const hasDdl = /CREATE\s+(TABLE|VIEW|SCHEMA)|ALTER\s+(TABLE|VIEW|SCHEMA)|DROP\s+(TABLE|VIEW|SCHEMA)/i.test(text);
    const importsAuthoringService = /import\s+com\.leumitdb\.(catalog|vdb)\..*(Repository|Service|Compiler)/.test(text) && !/CompiledVdbArtifactRepository/.test(text);
    if (hasDdl || importsAuthoringService) {
      fail(`Avatica runtime boundary contains possible authoring mutation or DDL path: ${rel}`);
    }
  }

  return failures;
}

function main() {
  const failures = analyzeSemanticShell();
  if (failures.length) {
    console.error('Semantic Shell static guard failed:');
    for (const failure of failures) console.error(`- ${failure}`);
    process.exit(1);
  }

  console.log('Semantic Shell static guard passed.');
}

const invokedPath = process.argv[1] ? path.resolve(process.argv[1]) : '';
if (invokedPath === fileURLToPath(import.meta.url)) main();
