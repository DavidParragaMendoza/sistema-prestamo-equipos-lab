import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react'
import { authApi } from '../api/authApi'
import { ApiError, type UsuarioSesion } from '../types/models'

interface AuthContextValue {
  usuario: UsuarioSesion | null
  cargando: boolean
  error: string | null
  login: (username: string, password: string) => Promise<void>
  logout: () => Promise<void>
  manejarNoAutorizado: (err: unknown) => boolean
  limpiarError: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<UsuarioSesion | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let activo = true
    authApi
      .me()
      .then((u) => {
        if (activo) setUsuario(u)
      })
      .catch(() => {
        if (activo) setUsuario(null)
      })
      .finally(() => {
        if (activo) setCargando(false)
      })
    return () => {
      activo = false
    }
  }, [])

  const login = useCallback(async (username: string, password: string) => {
    setError(null)
    try {
      const u = await authApi.login(username.trim(), password)
      setUsuario(u)
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'No se pudo iniciar sesion.'
      setError(msg)
      throw err
    }
  }, [])

  const logout = useCallback(async () => {
    setError(null)
    await authApi.logout()
    setUsuario(null)
  }, [])

  const manejarNoAutorizado = useCallback((err: unknown): boolean => {
    if (err instanceof ApiError && err.status === 401) {
      setUsuario(null)
      setError('Tu sesion expiro o no esta autenticada. Inicia sesion nuevamente.')
      return true
    }
    return false
  }, [])

  const limpiarError = useCallback(() => setError(null), [])

  return (
    <AuthContext.Provider
      value={{ usuario, cargando, error, login, logout, manejarNoAutorizado, limpiarError }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth debe usarse dentro de AuthProvider')
  }
  return ctx
}
