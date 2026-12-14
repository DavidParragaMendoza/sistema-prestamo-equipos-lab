import { useEffect, useState, type FormEvent } from 'react'
import type { CrearSolicitudPayload, EquipoDisponibilidad } from '../types/models'

interface FormularioSolicitudProps {
  equiposActivos: EquipoDisponibilidad[]
  equipoPreseleccionadoId: string
  inicioInicial: string
  finInicial: string
  onCrear: (payload: CrearSolicitudPayload) => Promise<void>
}

function normalizarIso(valorDatetimeLocal: string): string {
  return valorDatetimeLocal.length === 16 ? `${valorDatetimeLocal}:00` : valorDatetimeLocal
}

export function FormularioSolicitud({
  equiposActivos,
  equipoPreseleccionadoId,
  inicioInicial,
  finInicial,
  onCrear,
}: FormularioSolicitudProps) {
  const [unidadId, setUnidadId] = useState(equipoPreseleccionadoId)
  const [inicio, setInicio] = useState(inicioInicial)
  const [fin, setFin] = useState(finInicial)
  const [motivo, setMotivo] = useState('')
  const [validacionLocal, setValidacionLocal] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    if (equipoPreseleccionadoId) setUnidadId(equipoPreseleccionadoId)
  }, [equipoPreseleccionadoId])

  useEffect(() => {
    if (inicioInicial) setInicio(inicioInicial)
    if (finInicial) setFin(finInicial)
  }, [inicioInicial, finInicial])

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    setValidacionLocal(null)

    if (!unidadId) {
      setValidacionLocal('Selecciona una unidad de equipo.')
      return
    }
    if (!inicio || !fin || inicio >= fin) {
      setValidacionLocal('La fecha/hora de inicio debe ser estrictamente anterior a la de fin.')
      return
    }

    setEnviando(true)
    try {
      await onCrear({
        unidadId,
        inicio: normalizarIso(inicio),
        fin: normalizarIso(fin),
        motivo: motivo.trim() || undefined,
      })
      setMotivo('')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="card">
      <h2>Nueva Solicitud de Préstamo</h2>
      {validacionLocal && <div className="error-banner">{validacionLocal}</div>}

      <form onSubmit={onSubmit} className="form-grid">
        <label>
          Unidad
          <select value={unidadId} onChange={(e) => setUnidadId(e.target.value)} required>
            <option value="">— Seleccionar equipo activo —</option>
            {equiposActivos.map((eq) => (
              <option key={eq.id} value={eq.id}>
                {eq.nombre} ({eq.tipo})
              </option>
            ))}
          </select>
        </label>

        <label>
          Inicio
          <input type="datetime-local" value={inicio} onChange={(e) => setInicio(e.target.value)} required />
        </label>

        <label>
          Fin
          <input type="datetime-local" value={fin} onChange={(e) => setFin(e.target.value)} required />
        </label>

        <label className="full-width">
          Motivo (opcional)
          <input
            type="text"
            value={motivo}
            onChange={(e) => setMotivo(e.target.value)}
            placeholder="Ej. Práctica de laboratorio de redes"
          />
        </label>

        <div className="full-width">
          <button type="submit" className="btn-primary" disabled={enviando || equiposActivos.length === 0}>
            {enviando ? 'Enviando solicitud...' : 'Registrar solicitud'}
          </button>
        </div>
      </form>
    </section>
  )
}
