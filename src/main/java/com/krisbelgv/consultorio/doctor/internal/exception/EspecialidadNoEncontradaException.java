package com.krisbelgv.consultorio.doctor.internal.exception;

import java.util.List;

public class EspecialidadNoEncontradaException extends RuntimeException {

    private final List<Long> ids;

    public EspecialidadNoEncontradaException(List<Long> ids) {
      super("No se encontraron especialidades con los IDs: " + ids);
      this.ids = ids;
    }

  public List<Long> getIds() {
    return ids;
  }
}
