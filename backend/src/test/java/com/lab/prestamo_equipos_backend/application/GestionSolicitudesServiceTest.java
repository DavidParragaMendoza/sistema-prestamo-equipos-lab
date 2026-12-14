package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.AccesoDenegadoDominioException;
import com.lab.prestamo_equipos_backend.domain.ConflictoNegocioException;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.RolUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GestionSolicitudesServiceTest {

    private FakeEquipoUnidadRepository equipoRepo;
    private FakeSolicitudPrestamoRepository solicitudRepo;
    private AtomicReference<LocalDateTime> ahoraRef;
    private GestionEquiposService equiposService;
    private GestionSolicitudesService solicitudesService;

    @BeforeEach
    void setUp() {
        equipoRepo = new FakeEquipoUnidadRepository();
        solicitudRepo = new FakeSolicitudPrestamoRepository();
        ahoraRef = new AtomicReference<>(LocalDateTime.of(2026, 12, 10, 9, 0));
        equiposService = new GestionEquiposService(equipoRepo, solicitudRepo);
        solicitudesService = new GestionSolicitudesService(equipoRepo, solicitudRepo, ahoraRef::get);
    }

    @Test
    void cicloCompletoReservaAprobacionEntregaDevolucionConHistorial() {
        var unidad = equiposService.crearUnidad("Laptop Lenovo 01", "Laptop", "Lab 1");
        var inicio = LocalDateTime.of(2026, 12, 10, 10, 0);
        var fin = LocalDateTime.of(2026, 12, 10, 12, 0);

        var creada = solicitudesService.crearSolicitud(unidad.id(), "solicitante1", inicio, fin, "Taller");
        assertEquals(EstadoSolicitud.PENDIENTE, creada.estado());
        assertEquals(1, creada.historial().size());

        ahoraRef.set(LocalDateTime.of(2026, 12, 10, 9, 30));
        var aprobada = solicitudesService.aprobarSolicitud(creada.id(), "laboratorista1");
        assertEquals(EstadoSolicitud.APROBADA, aprobada.estado());
        assertNotNull(aprobada.aprobadaEn());
        assertEquals(2, aprobada.historial().size());

        ahoraRef.set(LocalDateTime.of(2026, 12, 10, 10, 15));
        var entregada = solicitudesService.registrarEntrega(creada.id(), "laboratorista1");
        assertEquals(EstadoSolicitud.ENTREGADA, entregada.estado());
        assertNotNull(entregada.entregadaEn());
        assertEquals(3, entregada.historial().size());

        ahoraRef.set(LocalDateTime.of(2026, 12, 10, 11, 50));
        var devuelta = solicitudesService.registrarDevolucion(creada.id(), "laboratorista1");
        assertEquals(EstadoSolicitud.DEVUELTA, devuelta.estado());
        assertNotNull(devuelta.devueltaEn());
        assertEquals(4, devuelta.historial().size());
    }

    @Test
    void moraBloqueaNuevasSolicitudesYDevolverEliminaBloqueoConservandoHistorial() {
        var u1 = equiposService.crearUnidad("Laptop 1", "Laptop", null);
        var u2 = equiposService.crearUnidad("Laptop 2", "Laptop", null);
        var inicio = LocalDateTime.of(2026, 12, 10, 10, 0);
        var fin = LocalDateTime.of(2026, 12, 10, 12, 0);

        var s1 = solicitudesService.crearSolicitud(u1.id(), "solicitante1", inicio, fin, "Practica");
        solicitudesService.aprobarSolicitud(s1.id(), "laboratorista1");
        ahoraRef.set(LocalDateTime.of(2026, 12, 10, 10, 0));
        solicitudesService.registrarEntrega(s1.id(), "laboratorista1");

        // Prestamo vencido (ahora > fin)
        ahoraRef.set(LocalDateTime.of(2026, 12, 10, 13, 0));
        assertThrows(ConflictoNegocioException.class, () ->
                solicitudesService.crearSolicitud(u2.id(), "solicitante1",
                        LocalDateTime.of(2026, 12, 10, 14, 0),
                        LocalDateTime.of(2026, 12, 10, 16, 0), "Otra"));

        // Devolver elimina el bloqueo pero conserva historial
        var devuelta = solicitudesService.registrarDevolucion(s1.id(), "laboratorista1");
        assertEquals(4, devuelta.historial().size());

        var s2 = solicitudesService.crearSolicitud(u2.id(), "solicitante1",
                LocalDateTime.of(2026, 12, 10, 14, 0),
                LocalDateTime.of(2026, 12, 10, 16, 0), "Otra");
        assertEquals(EstadoSolicitud.PENDIENTE, s2.estado());
        assertEquals(2, solicitudesService.listarTodas(new FiltroSolicitudes(null, null, null, null, null)).size());
    }

    @Test
    void aislacionDePropiedadEnConsultaYCancelacionYRechazo() {
        var unidad = equiposService.crearUnidad("Proyector 1", "Proyector", null);
        var inicio = LocalDateTime.of(2026, 12, 10, 10, 0);
        var fin = LocalDateTime.of(2026, 12, 10, 12, 0);

        var s1 = solicitudesService.crearSolicitud(unidad.id(), "solicitante1", inicio, fin, "Expo");

        assertThrows(AccesoDenegadoDominioException.class, () ->
                solicitudesService.obtenerDetalle(s1.id(), "solicitante2", RolUsuario.SOLICITANTE));
        assertThrows(AccesoDenegadoDominioException.class, () ->
                solicitudesService.cancelarSolicitud(s1.id(), "solicitante2"));

        assertNotNull(solicitudesService.obtenerDetalle(s1.id(), "laboratorista1", RolUsuario.LABORATORISTA));

        var cancelada = solicitudesService.cancelarSolicitud(s1.id(), "solicitante1");
        assertEquals(EstadoSolicitud.CANCELADA, cancelada.estado());
        assertNotNull(cancelada.canceladaEn());

        var s2 = solicitudesService.crearSolicitud(unidad.id(), "solicitante2", inicio, fin, "Otra");
        var rechazada = solicitudesService.rechazarSolicitud(s2.id(), "laboratorista1");
        assertEquals(EstadoSolicitud.RECHAZADA, rechazada.estado());
        assertNotNull(rechazada.rechazadaEn());
    }
}
