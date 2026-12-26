package com.krisbelgv.consultorio.doctor.internal.exception;

import com.krisbelgv.consultorio.shared.DiaSemana;

import java.time.LocalTime;

public class ConflictoHorarioException extends RuntimeException {

    private final DiaSemana diaSemana;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;

    public ConflictoHorarioException(DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        super("Ya existe un horario que se cruza con el rango solicitado: " + diaSemana + " de " + horaInicio +
                " a " + horaFin + ".");
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }
}
