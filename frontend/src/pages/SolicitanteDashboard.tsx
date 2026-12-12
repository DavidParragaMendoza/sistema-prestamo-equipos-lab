import { useCallback, useEffect, useMemo, useState } from 'react'
import { equiposApi } from '../api/equiposApi'
import { solicitudesApi } from '../api/solicitudesApi'
import { useAuth } from '../auth/AuthContext'
import { CatalogoEquipos } from '../components/CatalogoEquipos'
import { DetalleHistorialModal } from '../components/DetalleHistorialModal'
import { ErrorBanner } from '../components/ErrorBanner'
import { FormularioSolicitud } from '../components/FormularioSolicitud'
import { ListaSolicitudes } from '../components/ListaSolicitudes'
import type {
  CrearSolicitudPayload,
  EquipoDisponibilidad,
  EstadoSolicitud,
  SolicitudPrestamo,
} from '../types/models'

function normalizarIso(val: string): string {
  return val.length === 16 ? `${val}:00` : val
}

export function SolicitanteDashboard() {
  const { manejarNoAutorizado } = useAuth()
  const [equipos, setEquipos] = useState<EquipoDisponibilidad[]>([])
  const [solicitudes, setSolicitudes] = useState<SolicitudPrestamo[]>([])
  const [desde, setDesde] = useState('')
  const [hasta, setHasta] = useState('')
  const [equipoSeleccionadoId, setEquipoSeleccionadoId] = useState('')
  const [filtroEstado, setFiltroEstado] = useState<EstadoSolicitud | ''>('')
  const [busqueda, setBusqueda] = useState('')
  const [cargandoEquipos, setCargandoEquipos] = useState(false)
  const [procesandoId, setProcesandoId] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [exito, setExito] = useState<string | null>(null)
  const [detalleModal, setDetalleModal] = useState<SolicitudPrestamo | null>(null)

  const cargarEquipos = useCallback(
    async (rangoDesde?: string, rangoHasta?: string) => {
      setCargandoEquipos(true)
      try {
        const lista = await equiposApi.listar(
          rangoDesde ? normalizarIso(rangoDesde) : undefined,
          rangoHasta ? normalizarIso(rangoHasta) : undefined,
        )
        setEquipos(lista)
      } catch (err) {
        if (!manejarNoAutorizado(err)) {
          setError(err instanceof Error ? err.message : 'Error al cargar equipos.')
        }
      } finally {
        setCargandoEquipos(false)
      }
    },
    [manejarNoAutorizado],
  )

  const cargarSolicitudes = useCallback(
    async (estado: EstadoSolicitud | '') => {
      try {
        const lista = await solicitudesApi.listar(estado ? { estado } : undefined)
        setSolicitudes(lista)
      } catch (err) {
        if (!manejarNoAutorizado(err)) {
          setError(err instanceof Error ? err.message : 'Error al cargar tus solicitudes.')
        }
      }
    },
    [manejarNoAutorizado],
  )

  useEffect(() => {
    void cargarEquipos()
  }, [cargarEquipos])

  useEffect(() => {
    void cargarSolicitudes(filtroEstado)
  }, [cargarSolicitudes, filtroEstado])

  const nombresEquipos = useMemo(
    () => Object.fromEntries(equipos.map((e) => [e.id, `${e.nombre} (${e.tipo})`])),
    [equipos],
  )

  const equiposActivos = useMemo(() => equipos.filter((e) => e.estado === 'ACTIVA'), [equipos])

  async function onConsultarDisponibilidad() {
    setError(null)
    if (desde && hasta && desde >= hasta) {
      setError('El rango de consulta es inválido: "Desde" debe ser anterior a "Hasta".')
      return
    }
    await cargarEquipos(desde, hasta)
  }

  async function onLimpiarRango() {
    setDesde('')
    setHasta('')
    setError(null)
    await cargarEquipos()
  }

  async function onCrearSolicitud(payload: CrearSolicitudPayload) {
    setError(null)
    setExito(null)
    try {
      await solicitudesApi.crear(payload)
      setExito('Solicitud registrada correctamente en estado PENDIENTE.')
      await Promise.all([cargarSolicitudes(filtroEstado), cargarEquipos(desde || undefined, hasta || undefined)])
    } catch (err) {
      if (!manejarNoAutorizado(err)) {
        setError(err instanceof Error ? err.message : 'No se pudo registrar la solicitud.')
      }
    }
  }

  async function onCancelarSolicitud(id: string) {
    setError(null)
    setExito(null)
    setProcesandoId(id)
    try {
      await solicitudesApi.cancelar(id)
      setExito('Solicitud cancelada correctamente.')
      await Promise.all([cargarSolicitudes(filtroEstado), cargarEquipos(desde || undefined, hasta || undefined)])
    } catch (err) {
      if (!manejarNoAutorizado(err)) {
        setError(err instanceof Error ? err.message : 'No se pudo cancelar la solicitud.')
      }
    } finally {
      setProcesandoId(null)
    }
  }

  return (
    <div className="dashboard-stack">
      <ErrorBanner message={error} onClose={() => setError(null)} />
      {exito && (
        <div role="status" className="success-banner">
          <span>{exito}</span>
          <button type="button" className="btn-link" onClick={() => setExito(null)}>
            ×
          </button>
        </div>
      )}

      <CatalogoEquipos
        equipos={equipos}
        desde={desde}
        hasta={hasta}
        onDesdeChange={setDesde}
        onHastaChange={setHasta}
        onConsultarDisponibilidad={onConsultarDisponibilidad}
        onLimpiarRango={onLimpiarRango}
        onSeleccionarEquipo={(eq) => setEquipoSeleccionadoId(eq.id)}
        cargando={cargandoEquipos}
      />

      <FormularioSolicitud
        equiposActivos={equiposActivos}
        equipoPreseleccionadoId={equipoSeleccionadoId}
        inicioInicial={desde}
        finInicial={hasta}
        onCrear={onCrearSolicitud}
      />

      <ListaSolicitudes
        solicitudes={solicitudes}
        nombresEquipos={nombresEquipos}
        filtroEstado={filtroEstado}
        busqueda={busqueda}
        onFiltroEstadoChange={setFiltroEstado}
        onBusquedaChange={setBusqueda}
        onCancelar={onCancelarSolicitud}
        onVerHistorial={setDetalleModal}
        procesandoId={procesandoId}
      />

      <DetalleHistorialModal
        solicitud={detalleModal}
        nombreEquipo={detalleModal ? nombresEquipos[detalleModal.unidadId] : undefined}
        onClose={() => setDetalleModal(null)}
      />
    </div>
  )
}
