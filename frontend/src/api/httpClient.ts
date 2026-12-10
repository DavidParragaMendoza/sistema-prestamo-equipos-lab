import { ApiError, type CsrfTokenResponse } from '../types/models'

// Token CSRF almacenado solo en memoria RAM (nunca en localStorage ni sessionStorage)
let cachedCsrf: CsrfTokenResponse | null = null

export function resetCsrfToken(): void {
  cachedCsrf = null
}

export async function fetchCsrfToken(): Promise<CsrfTokenResponse> {
  const response = await fetch('/api/csrf', {
    method: 'GET',
    credentials: 'same-origin',
    headers: { Accept: 'application/json' },
  })
  if (!response.ok) {
    throw new ApiError(response.status, 'No se pudo obtener el token CSRF vigente.')
  }
  const data = (await response.json()) as CsrfTokenResponse
  cachedCsrf = data
  return data
}

async function parseErrorMessage(response: Response): Promise<string> {
  try {
    const data = (await response.json()) as { message?: string; error?: string }
    if (data.message) return data.message
    if (data.error) return data.error
  } catch {
    // Respuesta no JSON
  }
  return `Error HTTP ${response.status}`
}

export async function getJson<T>(url: string): Promise<T> {
  const response = await fetch(url, {
    method: 'GET',
    credentials: 'same-origin',
    headers: { Accept: 'application/json' },
  })
  if (!response.ok) {
    throw new ApiError(response.status, await parseErrorMessage(response))
  }
  return (await response.json()) as T
}

export async function mutateJson<T>(
  method: 'POST' | 'PUT' | 'PATCH' | 'DELETE',
  url: string,
  body?: unknown,
): Promise<T> {
  const csrf = cachedCsrf ?? (await fetchCsrfToken())

  const headers: Record<string, string> = {
    Accept: 'application/json',
    [csrf.headerName]: csrf.token,
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  const response = await fetch(url, {
    method,
    credentials: 'same-origin',
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (!response.ok) {
    throw new ApiError(response.status, await parseErrorMessage(response))
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}
