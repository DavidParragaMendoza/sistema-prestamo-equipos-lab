import { useState } from 'react'
import { useAuth } from '../auth/AuthContext'

export function Navbar() {
  const { usuario, logout } = useAuth()
  const [cerrando, setCerrando] = useState(false)

  if (!usuario) return null

  async function onLogout() {
    setCerrando(true)
    try {
      await logout()
    } finally {
      setCerrando(false)
    }
  }

  return (
    <header className="navbar">
      <div className="navbar-brand">
        <strong>Laboratorio · Préstamo de Equipos</strong>
      </div>
      <div className="navbar-user">
        <span className="badge badge-role">{usuario.rol}</span>
        <span>{usuario.username}</span>
        <button type="button" className="btn-secondary" onClick={onLogout} disabled={cerrando}>
          {cerrando ? 'Saliendo...' : 'Cerrar sesión'}
        </button>
      </div>
    </header>
  )
}
