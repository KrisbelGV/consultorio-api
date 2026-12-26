package com.krisbelgv.consultorio.doctor;

import java.util.List;

public record DoctorConEspecialidades (
        Doctor doctor,
        List<Especialidad> especialidades
) {
    public static DoctorConEspecialidades fromEntity(Doctor doctor, List<Especialidad> especialidades) {
        return new DoctorConEspecialidades(
                doctor,
                especialidades
        );
    }
}
