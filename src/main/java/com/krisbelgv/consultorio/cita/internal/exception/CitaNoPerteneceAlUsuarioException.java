package com.krisbelgv.consultorio.cita.internal.exception;

public class CitaNoPerteneceAlUsuarioException extends RuntimeException {
    private final Long id;

    public CitaNoPerteneceAlUsuarioException(Long id) {
        super("No tienes permiso para modificar esta cita.");
        this.id = id;
    }

    public Long getId() {
      return id;
    }
}
