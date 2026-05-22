#!/usr/bin/env node
import process from 'node:process'
import { checkPolicy } from './checker.mjs'

const rootDir = process.argv.includes('--root')
  ? process.argv[process.argv.indexOf('--root') + 1]
  : process.cwd()
const json = process.argv.includes('--json')

const result = await checkPolicy({ rootDir })

if (json) {
  console.log(JSON.stringify(result, null, 2))
} else if (result.passed) {
  console.log(`Shell policy check passed (${result.scannedFileCount} files scanned).`)
} else {
  console.error(`Shell policy check failed: ${result.findings.length} violation(s) in ${result.scannedFileCount} scanned file(s).`)
  for (const finding of result.findings) {
    console.error(
      `${finding.filePath}:${finding.lineNumber} ${finding.ruleId} ${finding.severity.toUpperCase()} ${finding.message}`,
    )
  }
}

process.exit(result.passed ? 0 : 1)
