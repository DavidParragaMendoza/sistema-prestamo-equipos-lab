package com.lab.prestamo_equipos_backend.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ReglasPrestamo {

    private ReglasPrestamo() {
    }

    public static boolean esUnidadDisponible(
            EquipoUnidad unidad,
            PeriodoReserva periodo,
            List<SolicitudPrestamo> solicitudesUnidad
    ) {
        if (unidad == null || !unidad.estaOperativa()) {
            return false;
        }
        if (periodo == null) {
            return true;
        }
        return !existeTraslape(periodo, solicitudesUnidad, null);
    }

    public static void validarCreacionSolicitud(
            EquipoUnidad unidad,
            PeriodoReserva periodo,
            List<SolicitudPrestamo> solicitudesUnidad,
            List<SolicitudPrestamo> solicitudesSolicitante,
            LocalDateTime ahora
    ) {
        if (unidad == null || !unidad.estaOperativa()) {
            throw new ConflictoNegocioException("La unidad esta fuera de servicio y no se puede reservar.");
        }
        validarSinMora(solicitudesSolicitante, ahora);
        if (existeTraslape(periodo, solicitudesUnidad, null)) {
            throw new ConflictoNegocioException("La unidad ya tiene una reserva aprobada o entregada que se traslapa con el periodo solicitado.");
        }
    }

    public static void validarAprobacion(
            EquipoUnidad unidad,
            SolicitudPrestamo solicitud,
            List<SolicitudPrestamo> solicitudesUnidad,
            List<SolicitudPrestamo> solicitudesSolicitante,
            LocalDateTime ahora
    ) {
        if (solicitud.estado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoNegocioException("Solo una solicitud pendiente puede aprobarse.");
        }
        if (unidad == null || !unidad.estaOperativa()) {
            throw new ConflictoNegocioException("No se puede aprobar una solicitud para una unidad fuera de servicio.");
        }
        validarSinMora(solicitudesSolicitante, ahora);
        if (existeTraslape(solicitud.periodo(), solicitudesUnidad, solicitud.id())) {
            throw new ConflictoNegocioException("No se puede aprobar porque el periodo se traslapa con otra solicitud aprobada o entregada.");
        }
    }

    public static void validarRechazo(SolicitudPrestamo solicitud) {
        if (solicitud.estado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoNegocioException("Solo una solicitud pendiente puede rechazarse.");
        }
    }

    public static void validarCancelacion(SolicitudPrestamo solicitud, String actorUsername) {
        if (!Objects.equals(solicitud.solicitanteUsername(), actorUsername)) {
            throw new AccesoDenegadoDominioException("Solo el propietario de la solicitud puede cancelarla.");
        }
        if (solicitud.estado() != EstadoSolicitud.PENDIENTE && solicitud.estado() != EstadoSolicitud.APROBADA) {
            throw new ConflictoNegocioException("Solo se puede cancelar una solicitud pendiente o aprobada antes de la entrega.");
        }
    }

    public static void validarEntrega(EquipoUnidad unidad, SolicitudPrestamo solicitud, LocalDateTime ahora) {
        if (solicitud.estado() != EstadoSolicitud.APROBADA) {
            throw new ConflictoNegocioException("Solo una solicitud aprobada puede pasar a entregada.");
        }
        if (unidad == null || !unidad.estaOperativa()) {
            throw new ConflictoNegocioException("No se puede entregar una unidad fuera de servicio.");
        }
        if (!solicitud.periodo().contieneEnInicioODurante(ahora)) {
            throw new ConflictoNegocioException("La entrega solo puede registrarse al inicio o durante el periodo aprobado.");
        }
    }

    public static void validarDevolucion(SolicitudPrestamo solicitud) {
        if (solicitud.estado() != EstadoSolicitud.ENTREGADA) {
            throw new ConflictoNegocioException("Solo un prestamo entregado puede devolverse.");
        }
    }

    public static void validarAccesoDetalle(SolicitudPrestamo solicitud, String actorUsername, RolUsuario actorRol) {
        if (actorRol == RolUsuario.LABORATORISTA) {
            return;
        }
        if (!Objects.equals(solicitud.solicitanteUsername(), actorUsername)) {
            throw new AccesoDenegadoDominioException("No tiene permiso para consultar solicitudes de otro usuario.");
        }
    }

    private static void validarSinMora(List<SolicitudPrestamo> solicitudesSolicitante, LocalDateTime ahora) {
        if (solicitudesSolicitante == null) {
            return;
        }
        boolean tieneMora = solicitudesSolicitante.stream()
                .anyMatch(s -> s.estaVencida(ahora));
        if (tieneMora) {
            throw new ConflictoNegocioException("El solicitante tiene un prestamo entregado, vencido y no devuelto.");
        }
    }

    private static boolean existeTraslape(
            PeriodoReserva periodo,
            List<SolicitudPrestamo> solicitudesUnidad,
            UUID excluirSolicitudId
    ) {
        if (solicitudesUnidad == null) {
            return false;
        }
        return solicitudesUnidad.stream()
                .filter(s -> excluirSolicitudId == null || !excluirSolicitudId.equals(s.id()))
                .filter(s -> s.estado().bloqueaDisponibilidad())
                .anyMatch(s -> s.periodo().seTraslapaCon(periodo));
    }
}
