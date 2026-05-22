import { execFile } from 'node:child_process'

const targets = [
  { name: 'backend', port: process.env.SERVER_PORT ?? '8080' },
  { name: 'frontend', port: process.env.VITE_PORT ?? '5173' },
]

const pidGroups = await Promise.all(
  targets.map(async ({ name, port }) => ({
    name,
    pids: await findListeningPids(port),
    port,
  })),
)

const pids = [...new Set(pidGroups.flatMap(({ pids }) => pids))]

for (const { name, pids: targetPids, port } of pidGroups) {
  if (targetPids.length === 0) {
    console.log(`[dev:kill] no ${name} process found on port ${port}`)
    continue
  }

  console.log(`[dev:kill] ${name} port ${port}: ${targetPids.join(', ')}`)
}

if (pids.length === 0) {
  process.exit(0)
}

signalPids(pids, 'SIGTERM')

await delay(1000)

const remainingPids = []
for (const { port } of targets) {
  remainingPids.push(...(await findListeningPids(port)))
}

const remainingUniquePids = [...new Set(remainingPids)]

if (remainingUniquePids.length > 0) {
  signalPids(remainingUniquePids, 'SIGKILL')
}

function signalPids(pids, signal) {
  for (const pid of pids) {
    try {
      process.kill(Number(pid), signal)
    } catch (error) {
      if (error.code !== 'ESRCH') {
        console.warn(`[dev:kill] failed to send ${signal} to ${pid}: ${error.message}`)
      }
    }
  }
}

async function findListeningPids(port) {
  const lsofPids = await runPidCommand('lsof', ['-ti', `tcp:${port}`])
  if (lsofPids !== null) {
    return lsofPids
  }

  const fuserPids = await runPidCommand('fuser', [`${port}/tcp`])
  if (fuserPids !== null) {
    return fuserPids
  }

  console.warn(`[dev:kill] could not inspect port ${port}; install lsof or fuser`)
  return []
}

function runPidCommand(command, args) {
  return new Promise((resolve) => {
    execFile(command, args, (error, stdout, stderr) => {
      if (error) {
        if (error.code === 'ENOENT') {
          resolve(null)
          return
        }

        resolve([])
        return
      }

      const output = `${stdout}\n${stderr}`.replaceAll(/^\s*\d+\/tcp:\s*/gm, '')
      resolve(output.match(/\d+/g) ?? [])
    })
  })
}

function delay(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}
