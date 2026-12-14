package com.lab.prestamo_equipos_backend.domain;

import java.time.LocalDateTime;

public record PeriodoReserva(LocalDateTime inicio, LocalDateTime fin) {

    public PeriodoReserva {
        if (inicio == null || fin == null) {
            throw new DatosInvalidosException("Las fechas de inicio y fin son obligatorias.");
        }
        if (!inicio.isBefore(fin)) {
            throw new DatosInvalidosException("La fecha de inicio debe ser estrictamente anterior a la fecha de fin.");
        }
    }

    public boolean seTraslapaCon(PeriodoReserva otro) {
        if (otro == null) {
            return false;
        }
        return this.inicio.isBefore(otro.fin) && otro.inicio.isBefore(this.fin);
    }

    public boolean contieneEnInicioODurante(LocalDateTime momento) {
        if (momento == null) {
            return false;
        }
        return !momento.isBefore(this.inicio) && !momento.isAfter(this.fin);
    }
}
