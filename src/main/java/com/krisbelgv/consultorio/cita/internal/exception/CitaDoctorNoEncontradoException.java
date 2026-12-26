package com.krisbelgv.consultorio.cita.internal.exception;

public class CitaDoctorNoEncontradoException extends RuntimeException {

    private final Long id;

    public CitaDoctorNoEncontradoException(Long id) {
        super("No se encontró un doctor con el ID: " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
