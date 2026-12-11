package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataEquipoUnidadRepository extends JpaRepository<EquipoUnidadEntity, UUID> {
}
