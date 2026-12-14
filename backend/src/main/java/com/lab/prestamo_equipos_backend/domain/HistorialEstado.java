package com.lab.prestamo_equipos_backend.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record HistorialEstado(
        UUID id,
        UUID solicitudId,
        EstadoSolicitud estadoAnterior,
        EstadoSolicitud estadoNuevo,
        String actorUsername,
        LocalDateTime fechaHora,
        String observacion
) {
}
