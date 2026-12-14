package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class FakeEquipoUnidadRepository implements EquipoUnidadRepositoryPort {

    private final Map<UUID, EquipoUnidad> storage = new LinkedHashMap<>();

    @Override
    public EquipoUnidad guardar(EquipoUnidad unidad) {
        storage.put(unidad.id(), unidad);
        return unidad;
    }

    @Override
    public Optional<EquipoUnidad> buscarPorId(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<EquipoUnidad> listarTodas() {
        return new ArrayList<>(storage.values());
    }
}
