package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.DatosInvalidosException;
import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.HistorialEstado;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.RecursoNoEncontradoException;
import com.lab.prestamo_equipos_backend.domain.ReglasPrestamo;
import com.lab.prestamo_equipos_backend.domain.RolUsuario;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import com.lab.prestamo_equipos_backend.ports.in.GestionSolicitudesUseCase;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;
import com.lab.prestamo_equipos_backend.ports.out.RelojPort;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GestionSolicitudesService implements GestionSolicitudesUseCase {

    private final EquipoUnidadRepositoryPort equipoRepo;
    private final SolicitudPrestamoRepositoryPort solicitudRepo;
    private final RelojPort reloj;

    public GestionSolicitudesService(
            EquipoUnidadRepositoryPort equipoRepo,
            SolicitudPrestamoRepositoryPort solicitudRepo,
            RelojPort reloj
    ) {
        this.equipoRepo = equipoRepo;
        this.solicitudRepo = solicitudRepo;
        this.reloj = reloj;
    }

    @Override
    public SolicitudPrestamo crearSolicitud(
            UUID unidadId,
            String solicitanteUsername,
            LocalDateTime inicio,
            LocalDateTime fin,
            String motivo
    ) {
        if (unidadId == null) {
            throw new DatosInvalidosException("El identificador de unidad es obligatorio.");
        }
        if (solicitanteUsername == null || solicitanteUsername.isBlank()) {
            throw new DatosInvalidosException("El usuario solicitante es obligatorio.");
        }
        var periodo = new PeriodoReserva(inicio, fin);
        var unidad = buscarUnidad(unidadId);
        var ahora = reloj.ahora();

        var solicitudesUnidad = solicitudRepo.buscarPorUnidadId(unidadId);
        var solicitudesSolicitante = solicitudRepo.buscarPorSolicitante(solicitanteUsername);
        ReglasPrestamo.validarCreacionSolicitud(unidad, periodo, solicitudesUnidad, solicitudesSolicitante, ahora);

        var solicitudId = UUID.randomUUID();
        var entradaHistorial = new HistorialEstado(
                UUID.randomUUID(), solicitudId, null, EstadoSolicitud.PENDIENTE,
                solicitanteUsername, ahora, "Solicitud creada"
        );
        var solicitud = new SolicitudPrestamo(
                solicitudId, unidadId, solicitanteUsername, periodo, motivo,
                EstadoSolicitud.PENDIENTE, ahora, null, null, null, null, null,
                List.of(entradaHistorial)
        );
        return solicitudRepo.guardar(solicitud);
    }

    @Override
    public List<SolicitudPrestamo> listarPropias(String solicitanteUsername, EstadoSolicitud estado) {
        if (solicitanteUsername == null || solicitanteUsername.isBlank()) {
            throw new DatosInvalidosException("El usuario solicitante es obligatorio.");
        }
        return solicitudRepo.buscarPorSolicitante(solicitanteUsername).stream()
                .filter(s -> estado == null || s.estado() == estado)
                .toList();
    }

    @Override
    public List<SolicitudPrestamo> listarTodas(FiltroSolicitudes filtro) {
        return solicitudRepo.buscarConFiltros(filtro);
    }

    @Override
    public SolicitudPrestamo obtenerDetalle(UUID solicitudId, String actorUsername, RolUsuario actorRol) {
        var solicitud = buscarSolicitud(solicitudId);
        ReglasPrestamo.validarAccesoDetalle(solicitud, actorUsername, actorRol);
        return solicitud;
    }

    @Override
    public SolicitudPrestamo cancelarSolicitud(UUID solicitudId, String solicitanteUsername) {
        var solicitud = buscarSolicitud(solicitudId);
        ReglasPrestamo.validarCancelacion(solicitud, solicitanteUsername);

        var ahora = reloj.ahora();
        var nuevoHistorial = agregarHistorial(solicitud, EstadoSolicitud.CANCELADA, solicitanteUsername, ahora, "Solicitud cancelada por el solicitante");
        var actualizada = new SolicitudPrestamo(
                solicitud.id(), solicitud.unidadId(), solicitud.solicitanteUsername(), solicitud.periodo(),
                solicitud.motivo(), EstadoSolicitud.CANCELADA, solicitud.creadaEn(),
                solicitud.aprobadaEn(), solicitud.rechazadaEn(), ahora,
                solicitud.entregadaEn(), solicitud.devueltaEn(), nuevoHistorial
        );
        return solicitudRepo.guardar(actualizada);
    }

    @Override
    public SolicitudPrestamo aprobarSolicitud(UUID solicitudId, String laboratoristaUsername) {
        var solicitud = buscarSolicitud(solicitudId);
        var unidad = buscarUnidad(solicitud.unidadId());
        var ahora = reloj.ahora();

        var solicitudesUnidad = solicitudRepo.buscarPorUnidadId(solicitud.unidadId());
        var solicitudesSolicitante = solicitudRepo.buscarPorSolicitante(solicitud.solicitanteUsername());
        ReglasPrestamo.validarAprobacion(unidad, solicitud, solicitudesUnidad, solicitudesSolicitante, ahora);

        var nuevoHistorial = agregarHistorial(solicitud, EstadoSolicitud.APROBADA, laboratoristaUsername, ahora, "Solicitud aprobada");
        var actualizada = new SolicitudPrestamo(
                solicitud.id(), solicitud.unidadId(), solicitud.solicitanteUsername(), solicitud.periodo(),
                solicitud.motivo(), EstadoSolicitud.APROBADA, solicitud.creadaEn(),
                ahora, solicitud.rechazadaEn(), solicitud.canceladaEn(),
                solicitud.entregadaEn(), solicitud.devueltaEn(), nuevoHistorial
        );
        return solicitudRepo.guardar(actualizada);
    }

    @Override
    public SolicitudPrestamo rechazarSolicitud(UUID solicitudId, String laboratoristaUsername) {
        var solicitud = buscarSolicitud(solicitudId);
        ReglasPrestamo.validarRechazo(solicitud);

        var ahora = reloj.ahora();
        var nuevoHistorial = agregarHistorial(solicitud, EstadoSolicitud.RECHAZADA, laboratoristaUsername, ahora, "Solicitud rechazada");
        var actualizada = new SolicitudPrestamo(
                solicitud.id(), solicitud.unidadId(), solicitud.solicitanteUsername(), solicitud.periodo(),
                solicitud.motivo(), EstadoSolicitud.RECHAZADA, solicitud.creadaEn(),
                solicitud.aprobadaEn(), ahora, solicitud.canceladaEn(),
                solicitud.entregadaEn(), solicitud.devueltaEn(), nuevoHistorial
        );
        return solicitudRepo.guardar(actualizada);
    }

    @Override
    public SolicitudPrestamo registrarEntrega(UUID solicitudId, String laboratoristaUsername) {
        var solicitud = buscarSolicitud(solicitudId);
        var unidad = buscarUnidad(solicitud.unidadId());
        var ahora = reloj.ahora();
        ReglasPrestamo.validarEntrega(unidad, solicitud, ahora);

        var nuevoHistorial = agregarHistorial(solicitud, EstadoSolicitud.ENTREGADA, laboratoristaUsername, ahora, "Equipo entregado");
        var actualizada = new SolicitudPrestamo(
                solicitud.id(), solicitud.unidadId(), solicitud.solicitanteUsername(), solicitud.periodo(),
                solicitud.motivo(), EstadoSolicitud.ENTREGADA, solicitud.creadaEn(),
                solicitud.aprobadaEn(), solicitud.rechazadaEn(), solicitud.canceladaEn(),
                ahora, solicitud.devueltaEn(), nuevoHistorial
        );
        return solicitudRepo.guardar(actualizada);
    }

    @Override
    public SolicitudPrestamo registrarDevolucion(UUID solicitudId, String laboratoristaUsername) {
        var solicitud = buscarSolicitud(solicitudId);
        ReglasPrestamo.validarDevolucion(solicitud);

        var ahora = reloj.ahora();
        var nuevoHistorial = agregarHistorial(solicitud, EstadoSolicitud.DEVUELTA, laboratoristaUsername, ahora, "Equipo devuelto");
        var actualizada = new SolicitudPrestamo(
                solicitud.id(), solicitud.unidadId(), solicitud.solicitanteUsername(), solicitud.periodo(),
                solicitud.motivo(), EstadoSolicitud.DEVUELTA, solicitud.creadaEn(),
                solicitud.aprobadaEn(), solicitud.rechazadaEn(), solicitud.canceladaEn(),
                solicitud.entregadaEn(), ahora, nuevoHistorial
        );
        return solicitudRepo.guardar(actualizada);
    }

    private EquipoUnidad buscarUnidad(UUID unidadId) {
        return equipoRepo.buscarPorId(unidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Unidad de equipo no encontrada: " + unidadId));
    }

    private SolicitudPrestamo buscarSolicitud(UUID solicitudId) {
        if (solicitudId == null) {
            throw new DatosInvalidosException("El identificador de solicitud es obligatorio.");
        }
        return solicitudRepo.buscarPorId(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada: " + solicitudId));
    }

    private List<HistorialEstado> agregarHistorial(
            SolicitudPrestamo solicitud,
            EstadoSolicitud nuevoEstado,
            String actorUsername,
            LocalDateTime ahora,
            String observacion
    ) {
        var lista = new ArrayList<>(solicitud.historial());
        lista.add(new HistorialEstado(
                UUID.randomUUID(), solicitud.id(), solicitud.estado(), nuevoEstado,
                actorUsername, ahora, observacion
        ));
        return lista;
    }
}
