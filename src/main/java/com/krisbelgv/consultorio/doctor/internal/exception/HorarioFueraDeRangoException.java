package com.krisbelgv.consultorio.doctor.internal.exception;

import java.time.LocalTime;

public class HorarioFueraDeRangoException extends RuntimeException {

    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final LocalTime apertura;
    private final LocalTime cierre;

    public HorarioFueraDeRangoException(LocalTime horaInicio, LocalTime horaFin, LocalTime apertura, LocalTime cierre) {
        super("El horario solicitado (" + horaInicio + "-" + horaFin + ") está fuera del horario de atención del " +
                "consultorio (" + apertura + "-" + cierre + ").");
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.apertura = apertura;
        this.cierre = cierre;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public LocalTime getApertura() {
        return apertura;
    }

    public LocalTime getCierre() {
        return cierre;
    }
}
