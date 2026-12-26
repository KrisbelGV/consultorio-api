package com.krisbelgv.consultorio.cita.commands;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.Especialidad;
import com.krisbelgv.consultorio.usuario.Usuario;

import java.time.LocalDateTime;

public record CrearCitaCommand (
        Long doctorId,
        Long especialidadId,
        LocalDateTime fechaHora,
        String motivo
) {
    public Cita toCita(Usuario usuario, Doctor doctor, Especialidad especialidad) {
        return new Cita(
                usuario,
                doctor,
                especialidad,
                fechaHora,
                motivo
        );
    }
}
