package com.lab.prestamo_equipos_backend.domain;

public enum EstadoSolicitud {
    PENDIENTE,
    APROBADA,
    RECHAZADA,
    CANCELADA,
    ENTREGADA,
    DEVUELTA;

    public boolean esTerminal() {
        return this == RECHAZADA || this == CANCELADA || this == DEVUELTA;
    }

    public boolean bloqueaDisponibilidad() {
        return this == APROBADA || this == ENTREGADA;
    }
}
