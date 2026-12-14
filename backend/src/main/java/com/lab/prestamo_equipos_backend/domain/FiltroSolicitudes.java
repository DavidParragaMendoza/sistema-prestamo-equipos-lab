package com.lab.prestamo_equipos_backend.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record FiltroSolicitudes(
        EstadoSolicitud estado,
        UUID unidadId,
        String solicitanteUsername,
        LocalDateTime desde,
        LocalDateTime hasta
) {
}
