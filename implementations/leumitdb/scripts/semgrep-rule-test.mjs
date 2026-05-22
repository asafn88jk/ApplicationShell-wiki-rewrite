import { spawnSync } from 'node:child_process'

const expected = new Map([
  ['leumitdb.no-client-fallback-command-handler', 2],
  ['leumitdb.no-component-exports-in-contributions', 1],
  ['leumitdb.no-direct-fetch-outside-api-boundary', 1],
  ['leumitdb.no-generic-surface-command-forwarding', 1],
  ['leumitdb.no-inline-workbench-command-construction', 3],
  ['leumitdb.no-jsx-in-contributions', 5],
  ['leumitdb.no-missing-capability-placeholders', 2],
  ['leumitdb.no-native-browser-modal', 1],
  ['leumitdb.no-operation-dialog-model-without-close-policy', 1],
  ['leumitdb.no-product-card-workbench-surface', 2],
  ['leumitdb.no-product-native-jsx-controls', 4],
  ['leumitdb.no-product-shell-region-css', 1],
  ['leumitdb.no-raw-editor-surface-actions', 2],
  ['leumitdb.no-react-import-in-contributions', 1],
  ['leumitdb.no-react-state-in-contributions', 3],
  ['leumitdb.no-settings-outside-overlayhost', 2],
  ['leumitdb.no-shell-control-primitives-in-client-ui', 2],
  ['leumitdb.no-shell-host-or-registry-in-contributions', 6],
])

const semgrep = spawnSync(
  'uvx',
  ['semgrep==1.163.0', '--no-git-ignore', '--config', '.semgrep.yml', '--json', 'semgrep/tests'],
  { encoding: 'utf8' },
)

if (semgrep.error) {
  throw semgrep.error
}

if (semgrep.status !== 0 && !semgrep.stdout.trim()) {
  process.stderr.write(semgrep.stderr)
  process.exit(semgrep.status ?? 1)
}

let report
try {
  report = JSON.parse(semgrep.stdout)
} catch (error) {
  process.stderr.write(semgrep.stderr)
  process.stderr.write(semgrep.stdout)
  throw error
}

const counts = new Map()
for (const result of report.results ?? []) {
  counts.set(result.check_id, (counts.get(result.check_id) ?? 0) + 1)
}

let failed = false
for (const [ruleId, expectedCount] of expected) {
  const actual = counts.get(ruleId) ?? 0
  if (actual !== expectedCount) {
    failed = true
    console.error(`[semgrep:test] ${ruleId}: expected ${expectedCount}, got ${actual}`)
  }
}

for (const ruleId of counts.keys()) {
  if (!expected.has(ruleId)) {
    failed = true
    console.error(`[semgrep:test] unexpected rule result: ${ruleId}`)
  }
}

const safeFindings = (report.results ?? []).filter((result) => result.path.includes('/good/'))
if (safeFindings.length > 0) {
  failed = true
  for (const finding of safeFindings) {
    console.error(`[semgrep:test] safe fixture finding: ${finding.check_id} ${finding.path}:${finding.start.line}`)
  }
}

if (failed) {
  process.exit(1)
}

console.log(`[semgrep:test] ${report.results.length} expected findings across ${expected.size} rules`)
