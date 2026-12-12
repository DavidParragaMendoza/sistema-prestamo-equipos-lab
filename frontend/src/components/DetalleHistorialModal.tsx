import type { SolicitudPrestamo } from '../types/models'

interface DetalleHistorialModalProps {
  solicitud: SolicitudPrestamo | null
  nombreEquipo?: string
  onClose: () => void
}

function formatearFecha(iso: string | null): string {
  if (!iso) return '—'
  return iso.replace('T', ' ').slice(0, 16)
}

export function DetalleHistorialModal({ solicitud, nombreEquipo, onClose }: DetalleHistorialModalProps) {
  if (!solicitud) return null

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label="Detalle e historial de solicitud">
      <div className="card modal-card">
        <div className="modal-header">
          <h3>Historial de Solicitud</h3>
          <button type="button" className="btn-link" onClick={onClose}>
            Cerrar ×
          </button>
        </div>

        <div className="detail-grid">
          <div>
            <strong>Equipo:</strong> {nombreEquipo ?? solicitud.unidadId}
          </div>
          <div>
            <strong>Solicitante:</strong> {solicitud.solicitanteUsername}
          </div>
          <div>
            <strong>Estado actual:</strong>{' '}
            <span className={`badge badge-${solicitud.estado.toLowerCase()}`}>{solicitud.estado}</span>
          </div>
          <div>
            <strong>Periodo:</strong> {formatearFecha(solicitud.inicio)} → {formatearFecha(solicitud.fin)}
          </div>
          <div>
            <strong>Motivo:</strong> {solicitud.motivo || 'Sin motivo registrado'}
          </div>
        </div>

        <div className="timestamps-grid">
          <small>Creada: {formatearFecha(solicitud.creadaEn)}</small>
          <small>Aprobada: {formatearFecha(solicitud.aprobadaEn)}</small>
          <small>Rechazada: {formatearFecha(solicitud.rechazadaEn)}</small>
          <small>Cancelada: {formatearFecha(solicitud.canceladaEn)}</small>
          <small>Entregada: {formatearFecha(solicitud.entregadaEn)}</small>
          <small>Devuelta: {formatearFecha(solicitud.devueltaEn)}</small>
        </div>

        <h4>Cambios de estado</h4>
        {solicitud.historial.length === 0 ? (
          <p className="muted">Sin registros de historial.</p>
        ) : (
          <ul className="history-list">
            {solicitud.historial.map((h) => (
              <li key={h.id}>
                <strong>{formatearFecha(h.fechaHora)}</strong> ·{' '}
                {h.estadoAnterior ? `${h.estadoAnterior} → ` : ''}
                <strong>{h.estadoNuevo}</strong> por <code>{h.actorUsername}</code>
                {h.observacion ? ` — ${h.observacion}` : ''}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
