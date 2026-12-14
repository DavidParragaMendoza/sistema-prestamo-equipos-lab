package com.lab.prestamo_equipos_backend.domain;

public class ConflictoNegocioException extends DomainException {
    public ConflictoNegocioException(String message) {
        super(message);
    }
}
