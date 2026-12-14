package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class FakeSolicitudPrestamoRepository implements SolicitudPrestamoRepositoryPort {

    private final Map<UUID, SolicitudPrestamo> storage = new LinkedHashMap<>();

    @Override
    public SolicitudPrestamo guardar(SolicitudPrestamo solicitud) {
        storage.put(solicitud.id(), solicitud);
        return solicitud;
    }

    @Override
    public Optional<SolicitudPrestamo> buscarPorId(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<SolicitudPrestamo> buscarPorUnidadId(UUID unidadId) {
        return storage.values().stream()
                .filter(s -> s.unidadId().equals(unidadId))
                .toList();
    }

    @Override
    public List<SolicitudPrestamo> buscarPorSolicitante(String solicitanteUsername) {
        return storage.values().stream()
                .filter(s -> s.solicitanteUsername().equals(solicitanteUsername))
                .toList();
    }

    @Override
    public List<SolicitudPrestamo> buscarConFiltros(FiltroSolicitudes filtro) {
        return storage.values().stream()
                .filter(s -> filtro == null || filtro.estado() == null || s.estado() == filtro.estado())
                .filter(s -> filtro == null || filtro.unidadId() == null || s.unidadId().equals(filtro.unidadId()))
                .filter(s -> filtro == null || filtro.solicitanteUsername() == null || filtro.solicitanteUsername().isBlank()
                        || s.solicitanteUsername().equals(filtro.solicitanteUsername()))
                .filter(s -> filtro == null || filtro.desde() == null || !s.periodo().fin().isBefore(filtro.desde()))
                .filter(s -> filtro == null || filtro.hasta() == null || !s.periodo().inicio().isAfter(filtro.hasta()))
                .toList();
    }
}
