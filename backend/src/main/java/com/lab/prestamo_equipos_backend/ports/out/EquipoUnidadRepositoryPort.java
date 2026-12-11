package com.lab.prestamo_equipos_backend.ports.out;

import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipoUnidadRepositoryPort {

    EquipoUnidad guardar(EquipoUnidad unidad);

    Optional<EquipoUnidad> buscarPorId(UUID id);

    List<EquipoUnidad> listarTodas();
}
