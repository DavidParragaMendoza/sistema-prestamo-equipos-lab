import { useState, type FormEvent } from 'react'
import type { EquipoDisponibilidad, EquipoPayload, EstadoUnidad } from '../types/models'

interface AdminCatalogoProps {
  equipos: EquipoDisponibilidad[]
  onCrear: (payload: EquipoPayload) => Promise<void>
  onActualizar: (id: string, payload: EquipoPayload) => Promise<void>
  onCambiarEstado: (id: string, estado: EstadoUnidad) => Promise<void>
  procesandoId: string | null
}

export function AdminCatalogo({
  equipos,
  onCrear,
  onActualizar,
  onCambiarEstado,
  procesandoId,
}: AdminCatalogoProps) {
  const [editandoId, setEditandoId] = useState<string | null>(null)
  const [nombre, setNombre] = useState('')
  const [tipo, setTipo] = useState('')
  const [descripcion, setDescripcion] = useState('')
  const [guardando, setGuardando] = useState(false)

  function iniciarEdicion(eq: EquipoDisponibilidad) {
    setEditandoId(eq.id)
    setNombre(eq.nombre)
    setTipo(eq.tipo)
    setDescripcion(eq.descripcion ?? '')
  }

  function cancelarEdicion() {
    setEditandoId(null)
    setNombre('')
    setTipo('')
    setDescripcion('')
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    if (!nombre.trim() || !tipo.trim()) return
    setGuardando(true)
    try {
      const payload: EquipoPayload = {
        nombre: nombre.trim(),
        tipo: tipo.trim(),
        descripcion: descripcion.trim() || undefined,
      }
      if (editandoId) {
        await onActualizar(editandoId, payload)
      } else {
        await onCrear(payload)
      }
      cancelarEdicion()
    } finally {
      setGuardando(false)
    }
  }

  return (
    <section className="card">
      <h2>Administración de Catálogo de Unidades</h2>

      <form onSubmit={onSubmit} className="form-grid">
        <label>
          Nombre de la unidad
          <input
            type="text"
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
            placeholder="Ej. Laptop Dell Latitude 03"
            required
          />
        </label>

        <label>
          Tipo
          <input
            type="text"
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
            placeholder="Ej. Laptop, Proyector, Osciloscopio"
            required
          />
        </label>

        <label className="full-width">
          Descripción (opcional)
          <input
            type="text"
            value={descripcion}
            onChange={(e) => setDescripcion(e.target.value)}
            placeholder="Ubicación o especificaciones"
          />
        </label>

        <div className="full-width actions-cell">
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Guardando...' : editandoId ? 'Guardar cambios' : 'Agregar unidad'}
          </button>
          {editandoId && (
            <button type="button" className="btn-secondary" onClick={cancelarEdicion}>
              Cancelar edición
            </button>
          )}
        </div>
      </form>

      {equipos.length === 0 ? (
        <p className="muted">Aún no hay unidades registradas.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Tipo</th>
                <th>Descripción</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {equipos.map((eq) => {
                const siguienteEstado: EstadoUnidad =
                  eq.estado === 'ACTIVA' ? 'FUERA_DE_SERVICIO' : 'ACTIVA'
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
                    <td className="actions-cell">
                      <button
                        type="button"
                        className="btn-secondary btn-sm"
                        onClick={() => iniciarEdicion(eq)}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className={eq.estado === 'ACTIVA' ? 'btn-danger btn-sm' : 'btn-primary btn-sm'}
                        disabled={procesandoId === eq.id}
                        onClick={() => onCambiarEstado(eq.id, siguienteEstado)}
                      >
                        {eq.estado === 'ACTIVA' ? 'Desactivar' : 'Reactivar'}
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
