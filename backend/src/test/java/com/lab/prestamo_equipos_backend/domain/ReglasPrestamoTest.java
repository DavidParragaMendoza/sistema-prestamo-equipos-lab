package com.lab.prestamo_equipos_backend.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglasPrestamoTest {

    private static final LocalDateTime T10 = LocalDateTime.of(2026, 12, 10, 10, 0);
    private static final LocalDateTime T12 = LocalDateTime.of(2026, 12, 10, 12, 0);
    private static final LocalDateTime T14 = LocalDateTime.of(2026, 12, 10, 14, 0);

    private EquipoUnidad unidad(EstadoUnidad estado) {
        return new EquipoUnidad(UUID.randomUUID(), "Laptop Dell 01", "Laptop", "Lab A", estado);
    }

    private SolicitudPrestamo solicitud(UUID unidadId, String solicitante, PeriodoReserva periodo, EstadoSolicitud estado) {
        return new SolicitudPrestamo(
                UUID.randomUUID(), unidadId, solicitante, periodo, "Practica", estado,
                T10.minusHours(2), null, null, null, null, null, List.of()
        );
    }

    @Test
    void bloqueaCreacionSiSolicitanteTienePrestamoEntregadoVencido() {
        var eq = unidad(EstadoUnidad.ACTIVA);
        var periodoAnterior = new PeriodoReserva(T10.minusDays(1), T12.minusDays(1));
        var entregadaVencida = solicitud(eq.id(), "solicitante1", periodoAnterior, EstadoSolicitud.ENTREGADA);
        var entregadaDevuelta = solicitud(eq.id(), "solicitante1", periodoAnterior, EstadoSolicitud.DEVUELTA);
        var nuevoPeriodo = new PeriodoReserva(T10, T12);

        // En el instante exacto de fin (ahora == fin) aun no esta vencida
        assertDoesNotThrow(() -> ReglasPrestamo.validarCreacionSolicitud(
                eq, nuevoPeriodo, List.of(), List.of(entregadaVencida), periodoAnterior.fin()));

        // Despues del fin (ahora > fin) bloquea
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarCreacionSolicitud(
                eq, nuevoPeriodo, List.of(), List.of(entregadaVencida), periodoAnterior.fin().plusMinutes(1)));

        // Si ya fue devuelta no bloquea
        assertDoesNotThrow(() -> ReglasPrestamo.validarCreacionSolicitud(
                eq, nuevoPeriodo, List.of(), List.of(entregadaDevuelta), T10));
    }

    @Test
    void rechazaTraslapeConAprobadaOEntregadaPeroPermiteConPendienteYContiguos() {
        var eq = unidad(EstadoUnidad.ACTIVA);
        var p10a12 = new PeriodoReserva(T10, T12);
        var p11a13 = new PeriodoReserva(T10.plusHours(1), T12.plusHours(1));
        var p12a14 = new PeriodoReserva(T12, T14);

        var aprobada = solicitud(eq.id(), "solicitante2", p10a12, EstadoSolicitud.APROBADA);
        var entregada = solicitud(eq.id(), "solicitante2", p10a12, EstadoSolicitud.ENTREGADA);
        var pendiente = solicitud(eq.id(), "solicitante2", p10a12, EstadoSolicitud.PENDIENTE);

        assertFalse(ReglasPrestamo.esUnidadDisponible(eq, p11a13, List.of(aprobada)));
        assertFalse(ReglasPrestamo.esUnidadDisponible(eq, p11a13, List.of(entregada)));
        assertTrue(ReglasPrestamo.esUnidadDisponible(eq, p11a13, List.of(pendiente)));
        assertTrue(ReglasPrestamo.esUnidadDisponible(eq, p12a14, List.of(aprobada)));

        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarCreacionSolicitud(
                eq, p11a13, List.of(aprobada), List.of(), T10.minusHours(1)));
        assertDoesNotThrow(() -> ReglasPrestamo.validarCreacionSolicitud(
                eq, p12a14, List.of(aprobada), List.of(), T10.minusHours(1)));
    }

    @Test
    void rechazaReservaAprobacionYEntregaSiUnidadEstaFueraDeServicio() {
        var eq = unidad(EstadoUnidad.FUERA_DE_SERVICIO);
        var p = new PeriodoReserva(T10, T12);
        var solPendiente = solicitud(eq.id(), "solicitante1", p, EstadoSolicitud.PENDIENTE);
        var solAprobada = solicitud(eq.id(), "solicitante1", p, EstadoSolicitud.APROBADA);

        assertFalse(ReglasPrestamo.esUnidadDisponible(eq, p, List.of()));
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarCreacionSolicitud(
                eq, p, List.of(), List.of(), T10.minusHours(1)));
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarAprobacion(
                eq, solPendiente, List.of(solPendiente), List.of(), T10.minusHours(1)));
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarEntrega(eq, solAprobada, T10));
    }

    @Test
    void validaEntregaSoloDentroDelPeriodoAprobado() {
        var eq = unidad(EstadoUnidad.ACTIVA);
        var p = new PeriodoReserva(T10, T12);
        var aprobada = solicitud(eq.id(), "solicitante1", p, EstadoSolicitud.APROBADA);

        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarEntrega(eq, aprobada, T10.minusMinutes(1)));
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarEntrega(eq, aprobada, T12.plusMinutes(1)));
        assertDoesNotThrow(() -> ReglasPrestamo.validarEntrega(eq, aprobada, T10));
        assertDoesNotThrow(() -> ReglasPrestamo.validarEntrega(eq, aprobada, T12));
    }

    @Test
    void rechazaTransicionesDesdeEstadosTerminalesEInvalidas() {
        var eq = unidad(EstadoUnidad.ACTIVA);
        var p = new PeriodoReserva(T10, T12);

        for (EstadoSolicitud terminal : List.of(EstadoSolicitud.RECHAZADA, EstadoSolicitud.CANCELADA, EstadoSolicitud.DEVUELTA)) {
            var s = solicitud(eq.id(), "solicitante1", p, terminal);
            assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarAprobacion(eq, s, List.of(s), List.of(), T10));
            assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarRechazo(s));
            assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarCancelacion(s, "solicitante1"));
            assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarEntrega(eq, s, T10));
            assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarDevolucion(s));
        }

        var entregada = solicitud(eq.id(), "solicitante1", p, EstadoSolicitud.ENTREGADA);
        assertThrows(ConflictoNegocioException.class, () -> ReglasPrestamo.validarCancelacion(entregada, "solicitante1"));
        assertDoesNotThrow(() -> ReglasPrestamo.validarDevolucion(entregada));
    }

    @Test
    void rechazaCancelacionYConsultaDeSolicitudAjenaParaSolicitante() {
        var eq = unidad(EstadoUnidad.ACTIVA);
        var s = solicitud(eq.id(), "solicitante1", new PeriodoReserva(T10, T12), EstadoSolicitud.PENDIENTE);

        assertThrows(AccesoDenegadoDominioException.class, () -> ReglasPrestamo.validarCancelacion(s, "solicitante2"));
        assertThrows(AccesoDenegadoDominioException.class, () -> ReglasPrestamo.validarAccesoDetalle(s, "solicitante2", RolUsuario.SOLICITANTE));
        assertDoesNotThrow(() -> ReglasPrestamo.validarAccesoDetalle(s, "solicitante1", RolUsuario.SOLICITANTE));
        assertDoesNotThrow(() -> ReglasPrestamo.validarAccesoDetalle(s, "laboratorista1", RolUsuario.LABORATORISTA));
    }
}
