#!/usr/bin/env node
import { spawnSync } from 'node:child_process';

const semgrepArgs = [
  'semgrep==1.163.0',
  '--jobs',
  '1',
  '--no-git-ignore',
  '--error',
  '--json',
  '--config',
  '.semgrep.yml',
  'frontend/src',
  'backend/src/main/java',
  '../../ApplicationShell/SemanticShell',
  '../../ApplicationShell/LeumitDB',
  '../../ApplicationShell/spec-system.md',
  '../../ApplicationShell/implementation-guardrail-authority.md',
];

const result = spawnSync('uvx', semgrepArgs, {
  cwd: process.cwd(),
  encoding: 'utf8',
  maxBuffer: 1024 * 1024 * 64,
});

if (result.stderr) {
  process.stderr.write(result.stderr);
}

let payload;
try {
  payload = JSON.parse(result.stdout || '{}');
} catch (error) {
  process.stdout.write(result.stdout || '');
  console.error(`Failed to parse Semgrep JSON output: ${error.message}`);
  process.exit(result.status || 1);
}

const scanned = payload.paths?.scanned?.length ?? 0;
const findings = payload.results?.length ?? 0;
console.log(`Semgrep scanned ${scanned} target(s); findings: ${findings}.`);

if (scanned <= 0) {
  console.error('Semgrep scanned zero targets. Check .semgrep.yml path filters and .semgrepignore.');
  process.exit(1);
}

if (result.status !== 0) {
  for (const finding of payload.results ?? []) {
    const path = finding.path ?? '<unknown>';
    const line = finding.start?.line ?? '?';
    const id = finding.check_id ?? '<unknown-rule>';
    console.error(`${path}:${line}: ${id}: ${finding.extra?.message ?? 'Semgrep finding'}`);
  }
  process.exit(result.status || 1);
}
