package com.lab.prestamo_equipos_backend.adapters.in.web.dto;

import com.lab.prestamo_equipos_backend.domain.EquipoDisponibilidad;
import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public final class EquipoDtos {

    private EquipoDtos() {
    }

    public record EquipoRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @NotBlank(message = "El tipo es obligatorio") String tipo,
            String descripcion
    ) {
    }

    public record CambiarEstadoRequest(
            @NotNull(message = "El estado es obligatorio") EstadoUnidad estado
    ) {
    }

    public record EquipoResponse(
            UUID id,
            String nombre,
            String tipo,
            String descripcion,
            EstadoUnidad estado
    ) {
        public static EquipoResponse from(EquipoUnidad u) {
            return new EquipoResponse(u.id(), u.nombre(), u.tipo(), u.descripcion(), u.estado());
        }
    }

    public record EquipoDisponibilidadResponse(
            UUID id,
            String nombre,
            String tipo,
            String descripcion,
            EstadoUnidad estado,
            boolean disponible
    ) {
        public static EquipoDisponibilidadResponse from(EquipoDisponibilidad d) {
            var u = d.unidad();
            return new EquipoDisponibilidadResponse(
                    u.id(), u.nombre(), u.tipo(), u.descripcion(), u.estado(), d.disponible()
            );
        }
    }
}
