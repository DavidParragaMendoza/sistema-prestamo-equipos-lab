package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.HistorialEstado;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;
import com.lab.prestamo_equipos_backend.ports.out.HealthCheckPort;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(PostgresTestcontainerConfig.class)
class PersistenceAdaptersIntegrationTest {

    @Autowired
    private EquipoUnidadRepositoryPort equipoPort;

    @Autowired
    private SolicitudPrestamoRepositoryPort solicitudPort;

    @Autowired
    private HealthCheckPort healthCheckPort;

    @Test
    void persisteEquiposSolicitudesHistorialOrdenadoYFiltrosEnPostgresReal() {
        assertTrue(healthCheckPort.baseDeDatosDisponible());

        var eqId = UUID.randomUUID();
        var unidad = new EquipoUnidad(eqId, "Osciloscopio Tek 01", "Instrumento", "Lab Electronica", EstadoUnidad.ACTIVA);
        equipoPort.guardar(unidad);

        var recuperadaEq = equipoPort.buscarPorId(eqId).orElseThrow();
        assertEquals("Osciloscopio Tek 01", recuperadaEq.nombre());

        var solId = UUID.randomUUID();
        var t10 = LocalDateTime.of(2026, 12, 12, 10, 0);
        var t12 = LocalDateTime.of(2026, 12, 12, 12, 0);
        var h1 = new HistorialEstado(UUID.randomUUID(), solId, null, EstadoSolicitud.PENDIENTE, "solicitante1", t10.minusHours(2), "Creada");
        var h2 = new HistorialEstado(UUID.randomUUID(), solId, EstadoSolicitud.PENDIENTE, EstadoSolicitud.APROBADA, "laboratorista1", t10.minusHours(1), "Aprobada");

        var sol = new SolicitudPrestamo(
                solId, eqId, "solicitante1", new PeriodoReserva(t10, t12), "Mediciones",
                EstadoSolicitud.APROBADA, t10.minusHours(2), t10.minusHours(1),
                null, null, null, null, List.of(h2, h1)
        );
        solicitudPort.guardar(sol);

        var recuperadaSol = solicitudPort.buscarPorId(solId).orElseThrow();
        assertEquals(EstadoSolicitud.APROBADA, recuperadaSol.estado());
        assertEquals(2, recuperadaSol.historial().size());
        // Verifica orden cronologico ASC desde PostgreSQL
        assertEquals(EstadoSolicitud.PENDIENTE, recuperadaSol.historial().get(0).estadoNuevo());
        assertEquals(EstadoSolicitud.APROBADA, recuperadaSol.historial().get(1).estadoNuevo());

        // Filtros todos nulos y filtros combinados
        assertTrue(solicitudPort.buscarConFiltros(new FiltroSolicitudes(null, null, null, null, null))
                .stream().anyMatch(s -> s.id().equals(solId)));
        var filtradas = solicitudPort.buscarConFiltros(
                new FiltroSolicitudes(EstadoSolicitud.APROBADA, eqId, "solicitante1", t10.minusMinutes(30), t12.plusMinutes(30))
        );
        assertEquals(1, filtradas.size());
        assertEquals(solId, filtradas.get(0).id());
    }
}
