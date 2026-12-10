package com.lab.prestamo_equipos_backend.ports.in;

import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.RolUsuario;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface GestionSolicitudesUseCase {

    SolicitudPrestamo crearSolicitud(
            UUID unidadId,
            String solicitanteUsername,
            LocalDateTime inicio,
            LocalDateTime fin,
            String motivo
    );

    List<SolicitudPrestamo> listarPropias(String solicitanteUsername, EstadoSolicitud estado);

    List<SolicitudPrestamo> listarTodas(FiltroSolicitudes filtro);

    SolicitudPrestamo obtenerDetalle(UUID solicitudId, String actorUsername, RolUsuario actorRol);

    SolicitudPrestamo cancelarSolicitud(UUID solicitudId, String solicitanteUsername);

    SolicitudPrestamo aprobarSolicitud(UUID solicitudId, String laboratoristaUsername);

    SolicitudPrestamo rechazarSolicitud(UUID solicitudId, String laboratoristaUsername);

    SolicitudPrestamo registrarEntrega(UUID solicitudId, String laboratoristaUsername);

    SolicitudPrestamo registrarDevolucion(UUID solicitudId, String laboratoristaUsername);
}
