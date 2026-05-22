#!/usr/bin/env node
import { access, readFile, readdir } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')
const REQUIRED_SHAPES = ['backend/src/main/resources/shacl/semantic-shapes.ttl']

async function main() {
  const findings = []
  for (const rel of REQUIRED_SHAPES) {
    const abs = path.join(REPO_ROOT, rel)
    try {
      await access(abs)
      const text = await readFile(abs, 'utf8')
      if (!text.includes('@prefix') || !text.includes('sh:')) findings.push(`${rel}: Turtle/SHACL content does not contain expected @prefix and sh: markers.`)
    } catch (error) {
      findings.push(`${rel}: ${error.message}`)
    }
  }
  const files = await readdir(path.join(REPO_ROOT, 'backend/src/main/resources/shacl')).catch(() => [])
  if (!files.some((file) => file.endsWith('.ttl'))) findings.push('backend/src/main/resources/shacl: no .ttl files found')
  if (findings.length > 0) {
    console.error(`SHACL contract validation failed: ${findings.length} finding(s).`)
    for (const finding of findings) console.error(`- ${finding}`)
    process.exit(1)
  }
  console.log(`SHACL contract validation passed (${files.filter((file) => file.endsWith('.ttl')).length} Turtle file(s)).`)
}

await main()
