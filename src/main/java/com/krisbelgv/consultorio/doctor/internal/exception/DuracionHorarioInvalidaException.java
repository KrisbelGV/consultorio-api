package com.krisbelgv.consultorio.doctor.internal.exception;

import java.time.Duration;
import java.time.LocalTime;

public class DuracionHorarioInvalidaException extends RuntimeException {

    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final Duration duracionMinima;

    public DuracionHorarioInvalidaException(LocalTime horaInicio, LocalTime horaFin, Duration duracionMinima) {
        super("El horario debe tener una duración mínima de " + duracionMinima.toMinutes() +
                " minutos. El rango solicitado fue de: " + horaInicio + " a " + horaFin + ".");
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.duracionMinima = duracionMinima;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public Duration getDuracionMinima() {
        return duracionMinima;
    }
}
