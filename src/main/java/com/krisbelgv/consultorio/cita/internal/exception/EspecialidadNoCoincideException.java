package com.krisbelgv.consultorio.cita.internal.exception;

public class EspecialidadNoCoincideException extends RuntimeException {
    private final Long doctorId;
    private final Long especialidadId;

    public EspecialidadNoCoincideException(Long doctorId, Long especialidadId) {
        super("El doctor con ID " + doctorId + " no ofrece la especialidad con ID " + especialidadId + ".");
        this.doctorId = doctorId;
        this.especialidadId = especialidadId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public Long getEspecialidadId() {
        return especialidadId;
    }
}
