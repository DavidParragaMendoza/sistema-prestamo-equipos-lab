import type { EquipoDisponibilidad, EquipoPayload, EquipoUnidad, EstadoUnidad } from '../types/models'
import { getJson, mutateJson } from './httpClient'

export const equiposApi = {
  async listar(desde?: string, hasta?: string): Promise<EquipoDisponibilidad[]> {
    const params = new URLSearchParams()
    if (desde && hasta) {
      params.set('desde', desde)
      params.set('hasta', hasta)
    }
    const query = params.toString() ? `?${params.toString()}` : ''
    return getJson<EquipoDisponibilidad[]>(`/api/equipos${query}`)
  },

  async crear(payload: EquipoPayload): Promise<EquipoUnidad> {
    return mutateJson<EquipoUnidad>('POST', '/api/equipos', payload)
  },

  async actualizar(id: string, payload: EquipoPayload): Promise<EquipoUnidad> {
    return mutateJson<EquipoUnidad>('PUT', `/api/equipos/${id}`, payload)
  },

  async cambiarEstado(id: string, estado: EstadoUnidad): Promise<EquipoUnidad> {
    return mutateJson<EquipoUnidad>('PATCH', `/api/equipos/${id}/estado`, { estado })
  },
}
