package com.lab.prestamo_equipos_backend.adapters.in.web.dto;

import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.HistorialEstado;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class SolicitudDtos {

    private SolicitudDtos() {
    }

    public record CrearSolicitudRequest(
            @NotNull(message = "La unidad es obligatoria") UUID unidadId,
            @NotNull(message = "La fecha de inicio es obligatoria") LocalDateTime inicio,
            @NotNull(message = "La fecha de fin es obligatoria") LocalDateTime fin,
            String motivo
    ) {
    }

    public record HistorialEstadoResponse(
            UUID id,
            EstadoSolicitud estadoAnterior,
            EstadoSolicitud estadoNuevo,
            String actorUsername,
            LocalDateTime fechaHora,
            String observacion
    ) {
        public static HistorialEstadoResponse from(HistorialEstado h) {
            return new HistorialEstadoResponse(
                    h.id(), h.estadoAnterior(), h.estadoNuevo(), h.actorUsername(), h.fechaHora(), h.observacion()
            );
        }
    }

    public record SolicitudResponse(
            UUID id,
            UUID unidadId,
            String solicitanteUsername,
            LocalDateTime inicio,
            LocalDateTime fin,
            String motivo,
            EstadoSolicitud estado,
            LocalDateTime creadaEn,
            LocalDateTime aprobadaEn,
            LocalDateTime rechazadaEn,
            LocalDateTime canceladaEn,
            LocalDateTime entregadaEn,
            LocalDateTime devueltaEn,
            List<HistorialEstadoResponse> historial
    ) {
        public static SolicitudResponse from(SolicitudPrestamo s) {
            return new SolicitudResponse(
                    s.id(),
                    s.unidadId(),
                    s.solicitanteUsername(),
                    s.periodo().inicio(),
                    s.periodo().fin(),
                    s.motivo(),
                    s.estado(),
                    s.creadaEn(),
                    s.aprobadaEn(),
                    s.rechazadaEn(),
                    s.canceladaEn(),
                    s.entregadaEn(),
                    s.devueltaEn(),
                    s.historial().stream().map(HistorialEstadoResponse::from).toList()
            );
        }
    }
}
