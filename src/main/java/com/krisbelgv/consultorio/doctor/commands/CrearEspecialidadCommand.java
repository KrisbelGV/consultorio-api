package com.krisbelgv.consultorio.doctor.commands;

import com.krisbelgv.consultorio.doctor.Especialidad;

public record CrearEspecialidadCommand(
        String nombre,
        String descripcion
) {
    public Especialidad toEntity() {
        return new Especialidad(
                nombre,
                descripcion
        );
    }
}
