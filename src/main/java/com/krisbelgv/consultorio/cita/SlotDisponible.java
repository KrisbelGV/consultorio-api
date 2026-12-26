package com.krisbelgv.consultorio.cita;

import java.time.LocalDateTime;

public record SlotDisponible (
        Long doctorId,
        String doctorNombre,
        LocalDateTime fechaHora
) {
}
