package com.krisbelgv.consultorio.doctor.internal.exception;

public class HorarioNoEncontradoException extends RuntimeException {

    private final Long id;

    public HorarioNoEncontradoException(Long id) {
        super("No se encontró un horario con el ID: " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
