import type { CrearSolicitudPayload, FiltroSolicitudes, SolicitudPrestamo } from '../types/models'
import { getJson, mutateJson } from './httpClient'

export const solicitudesApi = {
  async crear(payload: CrearSolicitudPayload): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', '/api/solicitudes', payload)
  },

  async listar(filtro?: FiltroSolicitudes): Promise<SolicitudPrestamo[]> {
    const params = new URLSearchParams()
    if (filtro?.estado) params.set('estado', filtro.estado)
    if (filtro?.unidadId) params.set('unidadId', filtro.unidadId)
    if (filtro?.solicitante) params.set('solicitante', filtro.solicitante)
    if (filtro?.desde) params.set('desde', filtro.desde)
    if (filtro?.hasta) params.set('hasta', filtro.hasta)
    const query = params.toString() ? `?${params.toString()}` : ''
    return getJson<SolicitudPrestamo[]>(`/api/solicitudes${query}`)
  },

  async obtenerDetalle(id: string): Promise<SolicitudPrestamo> {
    return getJson<SolicitudPrestamo>(`/api/solicitudes/${id}`)
  },

  async cancelar(id: string): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', `/api/solicitudes/${id}/cancelar`)
  },

  async aprobar(id: string): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', `/api/solicitudes/${id}/aprobar`)
  },

  async rechazar(id: string): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', `/api/solicitudes/${id}/rechazar`)
  },

  async entregar(id: string): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', `/api/solicitudes/${id}/entregar`)
  },

  async devolver(id: string): Promise<SolicitudPrestamo> {
    return mutateJson<SolicitudPrestamo>('POST', `/api/solicitudes/${id}/devolver`)
  },
}
