package com.krisbelgv.consultorio.cita.internal.exception;

import java.util.List;

public class CitaEspecialidadNoEncontradaException extends RuntimeException {

    private final List<Long> ids;

    public CitaEspecialidadNoEncontradaException(List<Long> ids) {
      super("No se encontraron especialidades con los IDs: " + ids);
      this.ids = ids;
    }

  public List<Long> getIds() {
    return ids;
  }
}
