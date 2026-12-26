package com.krisbelgv.consultorio.cita.internal.exception;

public class DoctorFueraDeHorarioException extends RuntimeException {
    private final Long id;

    public DoctorFueraDeHorarioException(Long id) {
        super("El doctor no tiene disponibilidad en el día y hora seleccionados.");
        this.id = id;
    }

    public Long getId() {
      return id;
    }
}
