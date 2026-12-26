package com.krisbelgv.consultorio.doctor.internal.exception;

public class DoctorNoEncontradoException extends RuntimeException {

    private final Long id;

    public DoctorNoEncontradoException(Long id) {
        super("No se encontró un doctor con el ID: " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
