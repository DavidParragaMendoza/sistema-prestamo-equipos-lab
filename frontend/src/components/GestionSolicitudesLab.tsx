import type {
  EquipoDisponibilidad,
  EstadoSolicitud,
  FiltroSolicitudes,
  SolicitudPrestamo,
} from '../types/models'

interface GestionSolicitudesLabProps {
  solicitudes: SolicitudPrestamo[]
  equipos: EquipoDisponibilidad[]
  nombresEquipos: Record<string, string>
  filtro: FiltroSolicitudes
  onFiltroChange: (filtro: FiltroSolicitudes) => void
  onAplicarFiltros: () => void
  onLimpiarFiltros: () => void
  onAprobar: (id: string) => Promise<void>
  onRechazar: (id: string) => Promise<void>
  onEntregar: (id: string) => Promise<void>
  onDevolver: (id: string) => Promise<void>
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

export function GestionSolicitudesLab({
  solicitudes,
  equipos,
  nombresEquipos,
  filtro,
  onFiltroChange,
  onAplicarFiltros,
  onLimpiarFiltros,
  onAprobar,
  onRechazar,
  onEntregar,
  onDevolver,
  onVerHistorial,
  procesandoId,
}: GestionSolicitudesLabProps) {
  return (
    <section className="card">
      <h2>Gestión de Solicitudes y Préstamos</h2>

      <div className="filter-grid">
        <label>
          Estado
          <select
            value={filtro.estado ?? ''}
            onChange={(e) => onFiltroChange({ ...filtro, estado: e.target.value as EstadoSolicitud | '' })}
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
          Unidad
          <select
            value={filtro.unidadId ?? ''}
            onChange={(e) => onFiltroChange({ ...filtro, unidadId: e.target.value })}
          >
            <option value="">Todas</option>
            {equipos.map((eq) => (
              <option key={eq.id} value={eq.id}>
                {eq.nombre}
              </option>
            ))}
          </select>
        </label>

        <label>
          Solicitante
          <input
            type="text"
            value={filtro.solicitante ?? ''}
            onChange={(e) => onFiltroChange({ ...filtro, solicitante: e.target.value })}
            placeholder="Ej. solicitante1"
          />
        </label>

        <label>
          Desde
          <input
            type="datetime-local"
            value={filtro.desde ?? ''}
            onChange={(e) => onFiltroChange({ ...filtro, desde: e.target.value })}
          />
        </label>

        <label>
          Hasta
          <input
            type="datetime-local"
            value={filtro.hasta ?? ''}
            onChange={(e) => onFiltroChange({ ...filtro, hasta: e.target.value })}
          />
        </label>

        <div className="filter-actions">
          <button type="button" className="btn-primary" onClick={onAplicarFiltros}>
            Filtrar
          </button>
          <button type="button" className="btn-secondary" onClick={onLimpiarFiltros}>
            Limpiar
          </button>
        </div>
      </div>

      {solicitudes.length === 0 ? (
        <p className="muted">No hay solicitudes que coincidan con los filtros.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Solicitante</th>
                <th>Equipo</th>
                <th>Periodo</th>
                <th>Motivo</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {solicitudes.map((s) => (
                <tr key={s.id}>
                  <td>
                    <code>{s.solicitanteUsername}</code>
                  </td>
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
                    {s.estado === 'PENDIENTE' && (
                      <>
                        <button
                          type="button"
                          className="btn-primary btn-sm"
                          disabled={procesandoId === s.id}
                          onClick={() => onAprobar(s.id)}
                        >
                          Aprobar
                        </button>
                        <button
                          type="button"
                          className="btn-danger btn-sm"
                          disabled={procesandoId === s.id}
                          onClick={() => onRechazar(s.id)}
                        >
                          Rechazar
                        </button>
                      </>
                    )}
                    {s.estado === 'APROBADA' && (
                      <button
                        type="button"
                        className="btn-primary btn-sm"
                        disabled={procesandoId === s.id}
                        onClick={() => onEntregar(s.id)}
                      >
                        Registrar entrega
                      </button>
                    )}
                    {s.estado === 'ENTREGADA' && (
                      <button
                        type="button"
                        className="btn-primary btn-sm"
                        disabled={procesandoId === s.id}
                        onClick={() => onDevolver(s.id)}
                      >
                        Registrar devolución
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
