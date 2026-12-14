import { AuthProvider, useAuth } from './auth/AuthContext'
import { Navbar } from './components/Navbar'
import { LaboratoristaDashboard } from './pages/LaboratoristaDashboard'
import { LoginPage } from './pages/LoginPage'
import { SolicitanteDashboard } from './pages/SolicitanteDashboard'

function AppContent() {
  const { usuario, cargando } = useAuth()

  if (cargando) {
    return (
      <main className="container">
        <p className="muted">Verificando sesión...</p>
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
        {usuario.rol === 'LABORATORISTA' ? <LaboratoristaDashboard /> : <SolicitanteDashboard />}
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
