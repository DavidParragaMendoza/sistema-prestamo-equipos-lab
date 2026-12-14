import type { EstadoSolicitud, SolicitudPrestamo } from '../types/models'

interface ListaSolicitudesProps {
  solicitudes: SolicitudPrestamo[]
  nombresEquipos: Record<string, string>
  filtroEstado: EstadoSolicitud | ''
  busqueda: string
  onFiltroEstadoChange: (estado: EstadoSolicitud | '') => void
  onBusquedaChange: (valor: string) => void
  onCancelar: (id: string) => Promise<void>
  onVerHistorial: (solicitud: SolicitudPrestamo) => void
  procesandoId: string | null
}

const ESTADOS: EstadoSolicitud[] = [
  'PENDIENTE',
  'APROBADA',
  'RECHAZADA',
  'CANCELADA',
  'ENTREGADA',
  'DEVUELTA',
]

function formatear(iso: string): string {
  return iso.replace('T', ' ').slice(0, 16)
}

export function ListaSolicitudes({
  solicitudes,
  nombresEquipos,
  filtroEstado,
  busqueda,
  onFiltroEstadoChange,
  onBusquedaChange,
  onCancelar,
  onVerHistorial,
  procesandoId,
}: ListaSolicitudesProps) {
  const termino = busqueda.trim().toLowerCase()
  const visibles = solicitudes.filter((s) => {
    if (!termino) return true
    const nombreEq = (nombresEquipos[s.unidadId] ?? s.unidadId).toLowerCase()
    const motivo = (s.motivo ?? '').toLowerCase()
    return nombreEq.includes(termino) || motivo.includes(termino) || s.estado.toLowerCase().includes(termino)
  })

  return (
    <section className="card">
      <h2>Mis Solicitudes</h2>

      <div className="filter-row">
        <label>
          Estado
          <select
            value={filtroEstado}
            onChange={(e) => onFiltroEstadoChange(e.target.value as EstadoSolicitud | '')}
          >
            <option value="">Todos</option>
            {ESTADOS.map((est) => (
              <option key={est} value={est}>
                {est}
              </option>
            ))}
          </select>
        </label>

        <label>
          Buscar
          <input
            type="search"
            value={busqueda}
            onChange={(e) => onBusquedaChange(e.target.value)}
            placeholder="Equipo o motivo..."
          />
        </label>
      </div>

      {visibles.length === 0 ? (
        <p className="muted">No tienes solicitudes para los criterios seleccionados.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Equipo</th>
                <th>Periodo</th>
                <th>Motivo</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {visibles.map((s) => {
                const puedeCancelar = s.estado === 'PENDIENTE' || s.estado === 'APROBADA'
                return (
                  <tr key={s.id}>
                    <td>{nombresEquipos[s.unidadId] ?? s.unidadId}</td>
                    <td>
                      {formatear(s.inicio)} → {formatear(s.fin)}
                    </td>
                    <td>{s.motivo || '—'}</td>
                    <td>
                      <span className={`badge badge-${s.estado.toLowerCase()}`}>{s.estado}</span>
                    </td>
                    <td className="actions-cell">
                      <button type="button" className="btn-secondary btn-sm" onClick={() => onVerHistorial(s)}>
                        Historial
                      </button>
                      {puedeCancelar && (
                        <button
                          type="button"
                          className="btn-danger btn-sm"
                          disabled={procesandoId === s.id}
                          onClick={() => onCancelar(s.id)}
                        >
                          {procesandoId === s.id ? 'Cancelando...' : 'Cancelar'}
                        </button>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
