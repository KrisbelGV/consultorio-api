package com.krisbelgv.consultorio.cita.commands;

import java.time.LocalDate;

public record ConsultarDisponibilidadCommand (
        Long doctorId,
        Long especialidadId,
        int limiteOpciones,
        LocalDate fecha,
        LocalDate desde,
        LocalDate hasta
){
}
