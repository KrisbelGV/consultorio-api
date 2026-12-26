package com.krisbelgv.consultorio.cita;

import java.time.LocalDateTime;
import java.util.List;

public record ResultadoDisponibilidad(
        List<SlotDisponible> opciones,
        LocalDateTime siguienteCursor
) {
}
