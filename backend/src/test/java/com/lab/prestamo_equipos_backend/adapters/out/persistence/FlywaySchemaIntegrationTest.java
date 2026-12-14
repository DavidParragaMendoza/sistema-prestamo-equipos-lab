package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTestcontainerConfig.class)
class FlywaySchemaIntegrationTest {

    @Autowired
    private SpringDataEquipoUnidadRepository equipoRepo;

    @Autowired
    private SpringDataSolicitudPrestamoRepository solicitudRepo;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persisteEquipoSolicitudEHistorialYValidaForeignKeyEnPostgres() {
        var eqId = UUID.randomUUID();
        var eq = new EquipoUnidadEntity(eqId, "Laptop Dell 01", "Laptop", "Lab 1", "ACTIVA");
        equipoRepo.saveAndFlush(eq);

        var solId = UUID.randomUUID();
        var t10 = LocalDateTime.of(2026, 12, 11, 10, 0);
        var sol = new SolicitudPrestamoEntity(
                solId, eqId, "solicitante1", t10, t10.plusHours(2), "Practica",
                "PENDIENTE", t10.minusHours(1), null, null, null, null, null
        );
        sol.agregarHistorial(new HistorialEstadoEntity(
                UUID.randomUUID(), sol, null, "PENDIENTE", "solicitante1", t10.minusHours(1), "Creada"
        ));
        solicitudRepo.saveAndFlush(sol);

        entityManager.clear();

        var recuperada = solicitudRepo.findById(solId).orElseThrow();
        assertEquals("PENDIENTE", recuperada.getEstado());
        assertEquals(1, recuperada.getHistorial().size());

        // Violacion de FK con unidad inexistente debe fallar en PostgreSQL
        var solHuerfana = new SolicitudPrestamoEntity(
                UUID.randomUUID(), UUID.randomUUID(), "solicitante1", t10, t10.plusHours(2),
                "Invalida", "PENDIENTE", t10.minusHours(1), null, null, null, null, null
        );
        assertThrows(DataIntegrityViolationException.class, () -> solicitudRepo.saveAndFlush(solHuerfana));
    }
}
