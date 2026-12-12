import { AuthProvider, useAuth } from './auth/AuthContext'
import { Navbar } from './components/Navbar'
import { LoginPage } from './pages/LoginPage'
import { SolicitanteDashboard } from './pages/SolicitanteDashboard'

function AppContent() {
  const { usuario, cargando } = useAuth()

  if (cargando) {
    return (
      <main className="container">
        <p>Verificando sesión...</p>
      </main>
    )
  }

  if (!usuario) {
    return <LoginPage />
  }

  return (
    <div className="app-shell">
      <Navbar />
      <main className="container">
        {usuario.rol === 'SOLICITANTE' ? (
          <SolicitanteDashboard />
        ) : (
          <section className="card">
            <h2>Panel LABORATORISTA</h2>
            <p>Sesión iniciada como {usuario.username}.</p>
          </section>
        )}
      </main>
    </div>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  )
}
