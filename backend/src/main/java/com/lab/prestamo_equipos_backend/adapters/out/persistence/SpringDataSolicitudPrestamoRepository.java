package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface SpringDataSolicitudPrestamoRepository
        extends JpaRepository<SolicitudPrestamoEntity, UUID>, JpaSpecificationExecutor<SolicitudPrestamoEntity> {

    List<SolicitudPrestamoEntity> findByUnidadId(UUID unidadId);

    List<SolicitudPrestamoEntity> findBySolicitanteUsernameOrderByCreadaEnDesc(String solicitanteUsername);
}
