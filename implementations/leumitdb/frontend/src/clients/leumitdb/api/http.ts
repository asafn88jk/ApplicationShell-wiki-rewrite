export type BackendErrorBody = {
  code?: string
  errorCode?: string
  fieldErrors?: Array<{ field: string; message: string }>
  message?: string
}

type CsrfTokenResponse = {
  headerName: string
  parameterName: string
  token: string
}

export class LeumitApiError extends Error {
  code?: string
  fieldErrors?: Array<{ field: string; message: string }>
  status: number

  constructor(status: number, body: BackendErrorBody | null) {
    super(body?.message || `LeumitDB request failed with HTTP ${status}`)
    this.name = 'LeumitApiError'
    this.status = status
    this.code = body?.errorCode ?? body?.code
    this.fieldErrors = body?.fieldErrors
  }
}

type FetchJsonOptions = Omit<RequestInit, 'body'> & {
  body?: unknown
}

const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS', 'TRACE'])

export async function fetchJson<T>(path: string, options: FetchJsonOptions = {}): Promise<T> {
  const headers = new Headers(options.headers)

  if (options.body !== undefined && !headers.has('content-type')) {
    headers.set('content-type', 'application/json')
  }

  await addCsrfHeaderIfNeeded(headers, options.method)

  const response = await fetch(path, {
    ...options,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
    credentials: 'include',
    headers,
  })

  if (!response.ok) {
    throw new LeumitApiError(response.status, await readErrorBody(response))
  }

  if (response.status === 204) {
    return undefined as T
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}

async function addCsrfHeaderIfNeeded(headers: Headers, method = 'GET') {
  if (SAFE_METHODS.has(method.toUpperCase())) {
    return
  }
  if (headers.has('X-XSRF-TOKEN')) {
    return
  }

  const csrfToken = await fetchCsrfToken()
  headers.set(csrfToken.headerName, csrfToken.token)
}

async function fetchCsrfToken(): Promise<CsrfTokenResponse> {
  const response = await fetch('/api/semantic-shell/csrf', { credentials: 'include' })

  if (!response.ok) {
    throw new LeumitApiError(response.status, await readErrorBody(response))
  }

  return (await response.json()) as CsrfTokenResponse
}

async function readErrorBody(response: Response): Promise<BackendErrorBody | null> {
  const contentType = response.headers.get('content-type') ?? ''

  if (!contentType.includes('application/json')) {
    return null
  }

  try {
    return (await response.json()) as BackendErrorBody
  } catch {
    return null
  }
}
