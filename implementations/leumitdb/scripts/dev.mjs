import { spawn } from 'node:child_process'
import http from 'node:http'
import https from 'node:https'
import net from 'node:net'
import { buildDevEnvironment } from './dev-env.mjs'

const backendPort = process.env.SERVER_PORT ?? String(await findOpenPort(8080))
const { backendEnv, frontendEnv } = buildDevEnvironment(process.env, backendPort)
const backendReadyUrl = new URL('/api/leumitdb/me', frontendEnv.VITE_API_BASE_URL)

if (!process.env.SERVER_PORT && backendPort !== '8080') {
  console.log(`[dev] backend port 8080 is busy; using ${backendPort}`)
}

const children = []
let shuttingDown = false
let requestedExitCode = 0

process.on('SIGINT', () => stopAll(130))
process.on('SIGTERM', () => stopAll(143))

const backend = startChild({
  args: ['run', 'dev:backend'],
  command: 'pnpm',
  env: backendEnv,
  name: 'backend',
})

try {
  console.log(`[dev] waiting for backend readiness at ${backendReadyUrl}`)
  await waitForHttpReady(backendReadyUrl, {
    isAborted: () => backend.child.exitCode !== null || backend.child.signalCode !== null,
    timeoutMs: 90_000,
  })
  console.log('[dev] backend ready; starting frontend')
  startChild({
    args: ['run', 'dev:frontend'],
    command: 'pnpm',
    env: frontendEnv,
    name: 'frontend',
  })
} catch (error) {
  console.error(`[dev] backend did not become ready: ${error.message}`)
  stopAll(1)
}

function startChild({ args, command, env, name }) {
  const child = spawn(command, args, {
    env,
    stdio: 'inherit',
  })
  const entry = { child, name }
  children.push(entry)

  child.once('spawn', () => {
    console.log(`[dev] started ${name}`)
  })

  child.on('error', (error) => {
    console.error(`[dev] failed to start ${name}:`, error)
    stopAll(1)
  })

  child.on('exit', (code, signal) => {
    if (!shuttingDown) {
      console.log(`[dev] ${name} exited${signal ? ` with ${signal}` : ` with ${code ?? 0}`}`)
      stopAll(code ?? 1)
      return
    }

    if (children.every(({ child }) => child.exitCode !== null || child.signalCode !== null)) {
      process.exit(requestedExitCode)
    }
  })

  return entry
}

function stopAll(exitCode) {
  requestedExitCode = exitCode

  if (!shuttingDown) {
    shuttingDown = true
    for (const { child } of children) {
      if (child.exitCode === null && child.signalCode === null) {
        child.kill('SIGTERM')
      }
    }
  }

  setTimeout(() => {
    for (const { child } of children) {
      if (child.exitCode === null && child.signalCode === null) {
        child.kill('SIGKILL')
      }
    }
    process.exit(requestedExitCode)
  }, 3000).unref()
}

async function waitForHttpReady(url, { isAborted, timeoutMs }) {
  const startedAt = Date.now()
  while (Date.now() - startedAt < timeoutMs) {
    if (isAborted()) {
      throw new Error('backend process exited before readiness check succeeded')
    }

    if (await hasHttpResponse(url)) {
      return
    }

    await delay(500)
  }

  throw new Error(`timed out after ${timeoutMs}ms waiting for ${url}`)
}

function hasHttpResponse(url) {
  return new Promise((resolve) => {
    const client = url.protocol === 'https:' ? https : http
    const request = client.request(
      url,
      {
        method: 'GET',
        timeout: 2000,
      },
      (response) => {
        response.resume()
        response.once('end', () => resolve(true))
      },
    )

    request.once('error', () => resolve(false))
    request.once('timeout', () => {
      request.destroy()
      resolve(false)
    })
    request.end()
  })
}

function delay(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

function findOpenPort(startPort) {
  return new Promise((resolve, reject) => {
    const tryPort = (port) => {
      const server = net.createServer()

      server.once('error', (error) => {
        if (error.code === 'EADDRINUSE') {
          tryPort(port + 1)
          return
        }

        reject(error)
      })

      server.once('listening', () => {
        server.close(() => resolve(port))
      })

      server.listen(port)
    }

    tryPort(startPort)
  })
}
