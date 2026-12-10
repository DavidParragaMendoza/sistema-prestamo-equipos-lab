package com.lab.prestamo_equipos_backend.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SolicitudPrestamo(
        UUID id,
        UUID unidadId,
        String solicitanteUsername,
        PeriodoReserva periodo,
        String motivo,
        EstadoSolicitud estado,
        LocalDateTime creadaEn,
        LocalDateTime aprobadaEn,
        LocalDateTime rechazadaEn,
        LocalDateTime canceladaEn,
        LocalDateTime entregadaEn,
        LocalDateTime devueltaEn,
        List<HistorialEstado> historial
) {
    public SolicitudPrestamo {
        historial = historial == null ? List.of() : List.copyOf(historial);
    }

    public boolean estaVencida(LocalDateTime ahora) {
        if (ahora == null) {
            throw new DatosInvalidosException("La fecha de evaluacion es obligatoria.");
        }
        return estado == EstadoSolicitud.ENTREGADA && ahora.isAfter(periodo.fin());
    }
}
