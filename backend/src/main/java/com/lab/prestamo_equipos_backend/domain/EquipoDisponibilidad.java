package com.lab.prestamo_equipos_backend.domain;

public record EquipoDisponibilidad(
        EquipoUnidad unidad,
        boolean disponible
) {
}
