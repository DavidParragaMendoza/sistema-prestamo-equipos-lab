package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.DatosInvalidosException;
import com.lab.prestamo_equipos_backend.domain.EquipoDisponibilidad;
import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.RecursoNoEncontradoException;
import com.lab.prestamo_equipos_backend.domain.ReglasPrestamo;
import com.lab.prestamo_equipos_backend.ports.in.GestionEquiposUseCase;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class GestionEquiposService implements GestionEquiposUseCase {

    private final EquipoUnidadRepositoryPort equipoRepo;
    private final SolicitudPrestamoRepositoryPort solicitudRepo;

    public GestionEquiposService(
            EquipoUnidadRepositoryPort equipoRepo,
            SolicitudPrestamoRepositoryPort solicitudRepo
    ) {
        this.equipoRepo = equipoRepo;
        this.solicitudRepo = solicitudRepo;
    }

    @Override
    public EquipoUnidad crearUnidad(String nombre, String tipo, String descripcion) {
        var unidad = new EquipoUnidad(UUID.randomUUID(), nombre, tipo, descripcion, EstadoUnidad.ACTIVA);
        return equipoRepo.guardar(unidad);
    }

    @Override
    public EquipoUnidad actualizarUnidad(UUID id, String nombre, String tipo, String descripcion) {
        var existente = obtenerUnidad(id);
        var actualizada = new EquipoUnidad(existente.id(), nombre, tipo, descripcion, existente.estado());
        return equipoRepo.guardar(actualizada);
    }

    @Override
    public EquipoUnidad cambiarEstadoUnidad(UUID id, EstadoUnidad nuevoEstado) {
        if (nuevoEstado == null) {
            throw new DatosInvalidosException("El nuevo estado de la unidad es obligatorio.");
        }
        var existente = obtenerUnidad(id);
        var actualizada = new EquipoUnidad(
                existente.id(),
                existente.nombre(),
                existente.tipo(),
                existente.descripcion(),
                nuevoEstado
        );
        return equipoRepo.guardar(actualizada);
    }

    @Override
    public EquipoUnidad obtenerUnidad(UUID id) {
        if (id == null) {
            throw new DatosInvalidosException("El identificador de la unidad es obligatorio.");
        }
        return equipoRepo.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Unidad de equipo no encontrada: " + id));
    }

    @Override
    public List<EquipoDisponibilidad> listarUnidades(LocalDateTime desde, LocalDateTime hasta) {
        if ((desde == null) != (hasta == null)) {
            throw new DatosInvalidosException("Debe proporcionar tanto 'desde' como 'hasta' para consultar disponibilidad por periodo.");
        }
        PeriodoReserva periodo = (desde != null) ? new PeriodoReserva(desde, hasta) : null;
        return equipoRepo.listarTodas().stream()
                .map(unidad -> {
                    var solicitudes = (periodo != null) ? solicitudRepo.buscarPorUnidadId(unidad.id()) : List.<com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo>of();
                    boolean disponible = ReglasPrestamo.esUnidadDisponible(unidad, periodo, solicitudes);
                    return new EquipoDisponibilidad(unidad, disponible);
                })
                .toList();
    }
}
