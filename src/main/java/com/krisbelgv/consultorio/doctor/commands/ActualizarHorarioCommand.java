package com.krisbelgv.consultorio.doctor.commands;

import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.Horario;

import java.time.LocalTime;

public record ActualizarHorarioCommand(
        Long doctorId,
        DiaSemana diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin
) {
    public Horario toEntity(Doctor doctor) {
        return new Horario(
                doctor,
                diaSemana,
                horaInicio,
                horaFin
        );
    }
}
