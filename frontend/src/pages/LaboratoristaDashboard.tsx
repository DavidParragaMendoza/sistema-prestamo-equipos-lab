import { useCallback, useEffect, useMemo, useState } from 'react'
import { equiposApi } from '../api/equiposApi'
import { solicitudesApi } from '../api/solicitudesApi'
import { useAuth } from '../auth/AuthContext'
import { AdminCatalogo } from '../components/AdminCatalogo'
import { DetalleHistorialModal } from '../components/DetalleHistorialModal'
import { ErrorBanner } from '../components/ErrorBanner'
import { GestionSolicitudesLab } from '../components/GestionSolicitudesLab'
import type {
  EquipoDisponibilidad,
  EquipoPayload,
  EstadoUnidad,
  FiltroSolicitudes,
  SolicitudPrestamo,
} from '../types/models'

function normalizarFiltro(f: FiltroSolicitudes): FiltroSolicitudes {
  return {
    estado: f.estado || undefined,
    unidadId: f.unidadId || undefined,
    solicitante: f.solicitante?.trim() || undefined,
    desde: f.desde ? (f.desde.length === 16 ? `${f.desde}:00` : f.desde) : undefined,
    hasta: f.hasta ? (f.hasta.length === 16 ? `${f.hasta}:00` : f.hasta) : undefined,
  }
}

export function LaboratoristaDashboard() {
  const { manejarNoAutorizado } = useAuth()
  const [equipos, setEquipos] = useState<EquipoDisponibilidad[]>([])
  const [solicitudes, setSolicitudes] = useState<SolicitudPrestamo[]>([])
  const [filtro, setFiltro] = useState<FiltroSolicitudes>({})
  const [procesandoId, setProcesandoId] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [exito, setExito] = useState<string | null>(null)
  const [detalleModal, setDetalleModal] = useState<SolicitudPrestamo | null>(null)

  const cargarEquipos = useCallback(async () => {
    try {
      setEquipos(await equiposApi.listar())
    } catch (err) {
      if (!manejarNoAutorizado(err)) {
        setError(err instanceof Error ? err.message : 'Error al cargar el catálogo.')
      }
    }
  }, [manejarNoAutorizado])

  const cargarSolicitudes = useCallback(
    async (f: FiltroSolicitudes) => {
      try {
        setSolicitudes(await solicitudesApi.listar(normalizarFiltro(f)))
      } catch (err) {
        if (!manejarNoAutorizado(err)) {
          setError(err instanceof Error ? err.message : 'Error al cargar las solicitudes.')
        }
      }
    },
    [manejarNoAutorizado],
  )

  useEffect(() => {
    void cargarEquipos()
    void cargarSolicitudes({})
  }, [cargarEquipos, cargarSolicitudes])

  const nombresEquipos = useMemo(
    () => Object.fromEntries(equipos.map((e) => [e.id, `${e.nombre} (${e.tipo})`])),
    [equipos],
  )

  async function ejecutarAccion(id: string | null, accion: () => Promise<unknown>, mensajeOk: string) {
    setError(null)
    setExito(null)
    if (id) setProcesandoId(id)
    try {
      await accion()
      setExito(mensajeOk)
      await Promise.all([cargarEquipos(), cargarSolicitudes(filtro)])
    } catch (err) {
      if (!manejarNoAutorizado(err)) {
        setError(err instanceof Error ? err.message : 'La operación fue rechazada.')
      }
    } finally {
      if (id) setProcesandoId(null)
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

      <AdminCatalogo
        equipos={equipos}
        procesandoId={procesandoId}
        onCrear={(p: EquipoPayload) =>
          ejecutarAccion(null, () => equiposApi.crear(p), 'Unidad creada correctamente.')
        }
        onActualizar={(id: string, p: EquipoPayload) =>
          ejecutarAccion(id, () => equiposApi.actualizar(id, p), 'Unidad actualizada correctamente.')
        }
        onCambiarEstado={(id: string, estado: EstadoUnidad) =>
          ejecutarAccion(id, () => equiposApi.cambiarEstado(id, estado), `Estado cambiado a ${estado}.`)
        }
      />

      <GestionSolicitudesLab
        solicitudes={solicitudes}
        equipos={equipos}
        nombresEquipos={nombresEquipos}
        filtro={filtro}
        onFiltroChange={setFiltro}
        onAplicarFiltros={() => void cargarSolicitudes(filtro)}
        onLimpiarFiltros={() => {
          setFiltro({})
          void cargarSolicitudes({})
        }}
        procesandoId={procesandoId}
        onAprobar={(id) =>
          ejecutarAccion(id, () => solicitudesApi.aprobar(id), 'Solicitud aprobada correctamente.')
        }
        onRechazar={(id) =>
          ejecutarAccion(id, () => solicitudesApi.rechazar(id), 'Solicitud rechazada.')
        }
        onEntregar={(id) =>
          ejecutarAccion(id, () => solicitudesApi.entregar(id), 'Entrega registrada correctamente.')
        }
        onDevolver={(id) =>
          ejecutarAccion(id, () => solicitudesApi.devolver(id), 'Devolución registrada correctamente.')
        }
        onVerHistorial={setDetalleModal}
      />

      <DetalleHistorialModal
        solicitud={detalleModal}
        nombreEquipo={detalleModal ? nombresEquipos[detalleModal.unidadId] : undefined}
        onClose={() => setDetalleModal(null)}
      />
    </div>
  )
}
