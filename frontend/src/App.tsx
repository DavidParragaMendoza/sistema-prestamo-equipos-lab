import { AuthProvider, useAuth } from './auth/AuthContext'
import { Navbar } from './components/Navbar'
import { LoginPage } from './pages/LoginPage'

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
        <section className="card">
          <h2>Panel {usuario.rol}</h2>
          <p>Sesión iniciada como {usuario.username}.</p>
        </section>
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
