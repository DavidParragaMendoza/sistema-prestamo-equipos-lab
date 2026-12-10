export type RolUsuario = 'SOLICITANTE' | 'LABORATORISTA'

export type EstadoUnidad = 'ACTIVA' | 'FUERA_DE_SERVICIO'

export type EstadoSolicitud =
  | 'PENDIENTE'
  | 'APROBADA'
  | 'RECHAZADA'
  | 'CANCELADA'
  | 'ENTREGADA'
  | 'DEVUELTA'

export interface UsuarioSesion {
  username: string
  rol: RolUsuario
}

export interface CsrfTokenResponse {
  headerName: string
  parameterName: string
  token: string
}

export interface EquipoUnidad {
  id: string
  nombre: string
  tipo: string
  descripcion: string | null
  estado: EstadoUnidad
}

export interface EquipoDisponibilidad extends EquipoUnidad {
  disponible: boolean
}

export interface HistorialEstado {
  id: string
  estadoAnterior: EstadoSolicitud | null
  estadoNuevo: EstadoSolicitud
  actorUsername: string
  fechaHora: string
  observacion: string | null
}

export interface SolicitudPrestamo {
  id: string
  unidadId: string
  solicitanteUsername: string
  inicio: string
  fin: string
  motivo: string | null
  estado: EstadoSolicitud
  creadaEn: string
  aprobadaEn: string | null
  rechazadaEn: string | null
  canceladaEn: string | null
  entregadaEn: string | null
  devueltaEn: string | null
  historial: HistorialEstado[]
}

export interface FiltroSolicitudes {
  estado?: EstadoSolicitud | ''
  unidadId?: string
  solicitante?: string
  desde?: string
  hasta?: string
}

export interface CrearSolicitudPayload {
  unidadId: string
  inicio: string
  fin: string
  motivo?: string
}

export interface EquipoPayload {
  nombre: string
  tipo: string
  descripcion?: string
}

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}
