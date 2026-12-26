package com.krisbelgv.consultorio.doctor.commands;

public record FiltrarDoctoresCommand(
        Long especialidadId,
        Boolean activo,
        boolean incluirEspecialidades
) {
}
