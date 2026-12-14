package com.lab.prestamo_equipos_backend.domain;

public class DatosInvalidosException extends DomainException {
    public DatosInvalidosException(String message) {
        super(message);
    }
}
