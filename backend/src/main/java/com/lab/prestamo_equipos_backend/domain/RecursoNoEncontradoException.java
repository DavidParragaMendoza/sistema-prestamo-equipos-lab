package com.lab.prestamo_equipos_backend.domain;

public class RecursoNoEncontradoException extends DomainException {
    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
