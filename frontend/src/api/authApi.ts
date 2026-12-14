import type { UsuarioSesion } from '../types/models'
import { fetchCsrfToken, getJson, mutateJson, resetCsrfToken } from './httpClient'

export const authApi = {
  async me(): Promise<UsuarioSesion> {
    return getJson<UsuarioSesion>('/api/auth/me')
  },

  async login(username: string, password: string): Promise<UsuarioSesion> {
    await fetchCsrfToken()
    const user = await mutateJson<UsuarioSesion>('POST', '/api/auth/login', { username, password })
    // Renueva token CSRF tras login porque el servidor invalida el anterior
    resetCsrfToken()
    await fetchCsrfToken()
    return user
  },

  async logout(): Promise<void> {
    try {
      await mutateJson<{ message: string }>('POST', '/api/auth/logout')
    } finally {
      // Renueva token CSRF tras logout para permitir un nuevo login limpio
      resetCsrfToken()
      try {
        await fetchCsrfToken()
      } catch {
        // Si falla la precarga, el proximo mutateJson lo solicitara de nuevo
      }
    }
  },
}
