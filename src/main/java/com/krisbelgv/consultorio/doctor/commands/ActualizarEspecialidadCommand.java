package com.krisbelgv.consultorio.doctor.commands;

import com.krisbelgv.consultorio.doctor.Especialidad;

public record ActualizarEspecialidadCommand(
        String nombre,
        String descripcion
) {
}
