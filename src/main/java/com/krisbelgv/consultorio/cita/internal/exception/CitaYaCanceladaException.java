package com.krisbelgv.consultorio.cita.internal.exception;

public class CitaYaCanceladaException extends RuntimeException {
    private final Long id;

    public CitaYaCanceladaException(Long id) {
        super("La cita ya se encuentra cancelada.");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
