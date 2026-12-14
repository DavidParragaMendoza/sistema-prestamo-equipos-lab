import type { EquipoDisponibilidad } from '../types/models'

interface CatalogoEquiposProps {
  equipos: EquipoDisponibilidad[]
  desde: string
  hasta: string
  onDesdeChange: (val: string) => void
  onHastaChange: (val: string) => void
  onConsultarDisponibilidad: () => void
  onLimpiarRango: () => void
  onSeleccionarEquipo: (equipo: EquipoDisponibilidad) => void
  cargando: boolean
}

export function CatalogoEquipos({
  equipos,
  desde,
  hasta,
  onDesdeChange,
  onHastaChange,
  onConsultarDisponibilidad,
  onLimpiarRango,
  onSeleccionarEquipo,
  cargando,
}: CatalogoEquiposProps) {
  return (
    <section className="card">
      <h2>Catálogo y Disponibilidad de Equipos</h2>

      <div className="filter-row">
        <label>
          Desde
          <input type="datetime-local" value={desde} onChange={(e) => onDesdeChange(e.target.value)} />
        </label>
        <label>
          Hasta
          <input type="datetime-local" value={hasta} onChange={(e) => onHastaChange(e.target.value)} />
        </label>
        <div className="filter-actions">
          <button
            type="button"
            className="btn-primary"
            onClick={onConsultarDisponibilidad}
            disabled={cargando || !desde || !hasta}
          >
            Consultar disponibilidad
          </button>
          {(desde || hasta) && (
            <button type="button" className="btn-secondary" onClick={onLimpiarRango} disabled={cargando}>
              Limpiar
            </button>
          )}
        </div>
      </div>

      {cargando ? (
        <p className="muted">Cargando equipos...</p>
      ) : equipos.length === 0 ? (
        <p className="muted">No hay unidades registradas en el catálogo.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Equipo</th>
                <th>Tipo</th>
                <th>Descripción</th>
                <th>Estado operativo</th>
                <th>Disponibilidad</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {equipos.map((eq) => {
                const puedeSolicitar = eq.estado === 'ACTIVA' && eq.disponible
                return (
                  <tr key={eq.id}>
                    <td>
                      <strong>{eq.nombre}</strong>
                    </td>
                    <td>{eq.tipo}</td>
                    <td>{eq.descripcion || '—'}</td>
                    <td>
                      <span className={`badge badge-${eq.estado.toLowerCase()}`}>{eq.estado}</span>
                    </td>
                    <td>
                      <span className={`badge ${puedeSolicitar ? 'badge-disponible' : 'badge-ocupado'}`}>
                        {puedeSolicitar ? 'Disponible' : 'No disponible'}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn-primary btn-sm"
                        disabled={!puedeSolicitar}
                        onClick={() => onSeleccionarEquipo(eq)}
                      >
                        Solicitar
                      </button>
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
