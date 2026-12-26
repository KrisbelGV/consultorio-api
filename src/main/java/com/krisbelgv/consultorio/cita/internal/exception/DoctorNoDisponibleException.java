package com.krisbelgv.consultorio.cita.internal.exception;

public class DoctorNoDisponibleException extends RuntimeException {
    private final Long doctorId;

    public DoctorNoDisponibleException(Long doctorId) {
        super("El doctor con ID " + doctorId + " no está disponible para agendar citas en este momento.");
        this.doctorId = doctorId;
    }

    public Long getDoctorId() {
        return doctorId;
    }
}
