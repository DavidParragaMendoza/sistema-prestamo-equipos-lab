import { useState, type FormEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import { ErrorBanner } from '../components/ErrorBanner'

export function LoginPage() {
  const { login, error, limpiarError } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    if (!username.trim() || !password) return
    setEnviando(true)
    try {
      await login(username, password)
    } catch {
      // Error ya reflejado en AuthContext
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="login-wrapper">
      <section className="card login-card">
        <h1>Préstamo de Equipos de Laboratorio</h1>
        <p className="subtitle">Inicia sesión con una cuenta sintética de demostración.</p>

        <ErrorBanner message={error} onClose={limpiarError} />

        <form onSubmit={onSubmit} className="form-stack">
          <label>
            Usuario
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Ej. solicitante1 o laboratorista1"
              autoComplete="username"
              required
            />
          </label>

          <label>
            Contraseña
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Contraseña de demostración"
              autoComplete="current-password"
              required
            />
          </label>

          <button type="submit" className="btn-primary" disabled={enviando}>
            {enviando ? 'Ingresando...' : 'Iniciar sesión'}
          </button>
        </form>

        <aside className="demo-accounts">
          <strong>Cuentas sintéticas disponibles:</strong>
          <ul>
            <li>
              <code>solicitante1</code> y <code>solicitante2</code> (Perfil <code>SOLICITANTE</code>)
            </li>
            <li>
              <code>laboratorista1</code> (Perfil <code>LABORATORISTA</code>)
            </li>
          </ul>
          <small>Sesión server-side con cookie y protección CSRF (sin almacenamiento en localStorage).</small>
        </aside>
      </section>
    </main>
  )
}
