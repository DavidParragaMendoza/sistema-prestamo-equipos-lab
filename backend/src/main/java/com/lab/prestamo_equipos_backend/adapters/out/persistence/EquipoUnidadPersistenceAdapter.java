package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EquipoUnidadPersistenceAdapter implements EquipoUnidadRepositoryPort {

    private final SpringDataEquipoUnidadRepository jpaRepo;

    public EquipoUnidadPersistenceAdapter(SpringDataEquipoUnidadRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    @Transactional
    public EquipoUnidad guardar(EquipoUnidad unidad) {
        var guardada = jpaRepo.saveAndFlush(PersistenceMapper.toEntity(unidad));
        return PersistenceMapper.toDomain(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EquipoUnidad> buscarPorId(UUID id) {
        return jpaRepo.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipoUnidad> listarTodas() {
        return jpaRepo.findAll().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }
}
