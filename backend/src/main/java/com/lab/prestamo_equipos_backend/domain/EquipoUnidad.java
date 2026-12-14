package com.lab.prestamo_equipos_backend.domain;

import java.util.UUID;

public record EquipoUnidad(
        UUID id,
        String nombre,
        String tipo,
        String descripcion,
        EstadoUnidad estado
) {
    public EquipoUnidad {
        if (id == null) {
            throw new DatosInvalidosException("El identificador de la unidad es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException("El nombre de la unidad es obligatorio.");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new DatosInvalidosException("El tipo de la unidad es obligatorio.");
        }
        if (estado == null) {
            throw new DatosInvalidosException("El estado de la unidad es obligatorio.");
        }
    }

    public boolean estaOperativa() {
        return estado == EstadoUnidad.ACTIVA;
    }
}
