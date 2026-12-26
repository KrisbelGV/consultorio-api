package com.krisbelgv.consultorio.doctor.commands;

import com.krisbelgv.consultorio.doctor.Doctor;

import java.util.List;

public record CrearDoctorCommand(
        String nombre,
        String correo,
        String telefono,
        String matricula,
        List<Long> especialidadIds
) {
    public Doctor toDoctor(){
        return new Doctor(
                nombre,
                correo,
                telefono,
                matricula
        );
    }
}
