package com.krisbelgv.consultorio.cita.internal.exception;

public class CitaNoEncontradaException extends RuntimeException {
    private final Long id;

    public CitaNoEncontradaException(Long id) {
        super("No se encontró una cita con el ID: " + id);
        this.id = id;
    }

  public Long getId() {
    return id;
  }
}
