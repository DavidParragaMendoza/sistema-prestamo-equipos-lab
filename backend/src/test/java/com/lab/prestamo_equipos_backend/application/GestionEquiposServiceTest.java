package com.lab.prestamo_equipos_backend.application;

import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.RecursoNoEncontradoException;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestionEquiposServiceTest {

    private FakeEquipoUnidadRepository equipoRepo;
    private FakeSolicitudPrestamoRepository solicitudRepo;
    private GestionEquiposService service;

    @BeforeEach
    void setUp() {
        equipoRepo = new FakeEquipoUnidadRepository();
        solicitudRepo = new FakeSolicitudPrestamoRepository();
        service = new GestionEquiposService(equipoRepo, solicitudRepo);
    }

    @Test
    void creaActualizaYDesactivaUnidadSinBorrarla() {
        var creada = service.crearUnidad("Proyector Epson 01", "Proyector", "Aula 102");
        assertEquals(EstadoUnidad.ACTIVA, creada.estado());

        var actualizada = service.actualizarUnidad(creada.id(), "Proyector Epson 01 HD", "Proyector", "Lab B");
        assertEquals("Proyector Epson 01 HD", actualizada.nombre());

        var desactivada = service.cambiarEstadoUnidad(creada.id(), EstadoUnidad.FUERA_DE_SERVICIO);
        assertEquals(EstadoUnidad.FUERA_DE_SERVICIO, desactivada.estado());
        assertEquals(1, equipoRepo.listarTodas().size());
    }

    @Test
    void calculaDisponibilidadPorRangoYEstadoOperativo() {
        var activa = service.crearUnidad("Laptop HP 01", "Laptop", "Lab A");
        var fuera = service.crearUnidad("Osciloscopio 02", "Instrumento", "Lab E");
        service.cambiarEstadoUnidad(fuera.id(), EstadoUnidad.FUERA_DE_SERVICIO);

        var t10 = LocalDateTime.of(2026, 12, 10, 10, 0);
        var t12 = LocalDateTime.of(2026, 12, 10, 12, 0);
        var t14 = LocalDateTime.of(2026, 12, 10, 14, 0);

        solicitudRepo.guardar(new SolicitudPrestamo(
                UUID.randomUUID(), activa.id(), "solicitante1", new PeriodoReserva(t10, t12), "Uso",
                EstadoSolicitud.APROBADA, t10.minusHours(1), t10.minusMinutes(30), null, null, null, null, List.of()
        ));

        var enConflicto = service.listarUnidades(t10.plusHours(1), t12.plusHours(1));
        assertFalse(enConflicto.stream().filter(d -> d.unidad().id().equals(activa.id())).findFirst().orElseThrow().disponible());
        assertFalse(enConflicto.stream().filter(d -> d.unidad().id().equals(fuera.id())).findFirst().orElseThrow().disponible());

        var contiguo = service.listarUnidades(t12, t14);
        assertTrue(contiguo.stream().filter(d -> d.unidad().id().equals(activa.id())).findFirst().orElseThrow().disponible());
    }

    @Test
    void lanzaNoEncontradoSiUnidadNoExiste() {
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerUnidad(UUID.randomUUID()));
    }
}
