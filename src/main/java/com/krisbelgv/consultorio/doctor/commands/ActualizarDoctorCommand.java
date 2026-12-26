package com.krisbelgv.consultorio.doctor.commands;

import java.util.List;

public record ActualizarDoctorCommand(
        String nombre,
        String correo,
        String telefono,
        String matricula,
        Boolean activo,
        List<Long> especialidadIds
) {
}