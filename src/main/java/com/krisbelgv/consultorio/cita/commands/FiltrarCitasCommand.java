package com.krisbelgv.consultorio.cita.commands;

import com.krisbelgv.consultorio.cita.EstadoCita;

import java.time.LocalDate;

public record FiltrarCitasCommand(
        EstadoCita estado,
        LocalDate fecha,
        LocalDate desde,
        LocalDate hasta,
        String turno
) {
}
