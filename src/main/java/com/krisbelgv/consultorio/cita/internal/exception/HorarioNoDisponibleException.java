package com.krisbelgv.consultorio.cita.internal.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HorarioNoDisponibleException extends RuntimeException {
    private final LocalDateTime fechaHora;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    public HorarioNoDisponibleException(LocalDateTime fechaHora) {
        super("El horario seleccionado para el " + fechaHora.format(FORMATO) + " no está disponible.");
        this.fechaHora = fechaHora;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
