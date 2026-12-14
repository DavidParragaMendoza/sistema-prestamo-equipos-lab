package com.lab.prestamo_equipos_backend.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodoReservaTest {

    @Test
    void rechazaPeriodoConInicioIgualOPosteriorAFinONulo() {
        var t = LocalDateTime.of(2026, 12, 10, 10, 0);
        assertThrows(DatosInvalidosException.class, () -> new PeriodoReserva(t, t));
        assertThrows(DatosInvalidosException.class, () -> new PeriodoReserva(t.plusHours(1), t));
        assertThrows(DatosInvalidosException.class, () -> new PeriodoReserva(null, t));
        assertThrows(DatosInvalidosException.class, () -> new PeriodoReserva(t, null));
    }

    @Test
    void periodosContiguosNoSeTraslapanYParcialesSi() {
        var a = new PeriodoReserva(
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 12, 0)
        );
        var contiguo = new PeriodoReserva(
                LocalDateTime.of(2026, 12, 10, 12, 0),
                LocalDateTime.of(2026, 12, 10, 14, 0)
        );
        var traslapado = new PeriodoReserva(
                LocalDateTime.of(2026, 12, 10, 11, 30),
                LocalDateTime.of(2026, 12, 10, 13, 0)
        );

        assertFalse(a.seTraslapaCon(contiguo));
        assertFalse(contiguo.seTraslapaCon(a));
        assertTrue(a.seTraslapaCon(traslapado));
        assertTrue(traslapado.seTraslapaCon(a));
    }
}
