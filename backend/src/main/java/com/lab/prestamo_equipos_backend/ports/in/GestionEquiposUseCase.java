package com.lab.prestamo_equipos_backend.ports.in;

import com.lab.prestamo_equipos_backend.domain.EquipoDisponibilidad;
import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface GestionEquiposUseCase {

    EquipoUnidad crearUnidad(String nombre, String tipo, String descripcion);

    EquipoUnidad actualizarUnidad(UUID id, String nombre, String tipo, String descripcion);

    EquipoUnidad cambiarEstadoUnidad(UUID id, EstadoUnidad nuevoEstado);

    EquipoUnidad obtenerUnidad(UUID id);

    List<EquipoDisponibilidad> listarUnidades(LocalDateTime desde, LocalDateTime hasta);
}
