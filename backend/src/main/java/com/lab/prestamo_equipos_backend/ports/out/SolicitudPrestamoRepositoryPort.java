package com.lab.prestamo_equipos_backend.ports.out;

import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitudPrestamoRepositoryPort {

    SolicitudPrestamo guardar(SolicitudPrestamo solicitud);

    Optional<SolicitudPrestamo> buscarPorId(UUID id);

    List<SolicitudPrestamo> buscarPorUnidadId(UUID unidadId);

    List<SolicitudPrestamo> buscarPorSolicitante(String solicitanteUsername);

    List<SolicitudPrestamo> buscarConFiltros(FiltroSolicitudes filtro);
}
