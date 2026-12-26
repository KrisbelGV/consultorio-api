package com.krisbelgv.consultorio.doctor.commands;

import com.krisbelgv.consultorio.shared.DiaSemana;

public record FiltrarHorariosCommand(
        Long doctorId,
        DiaSemana diaSemana
) {
}
