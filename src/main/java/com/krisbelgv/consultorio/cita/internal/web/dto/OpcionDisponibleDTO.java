package com.krisbelgv.consultorio.cita.internal.web.dto;

import com.krisbelgv.consultorio.cita.SlotDisponible;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Una opción de horario disponible.")
public record OpcionDisponibleDTO (
        @Schema(description = "ID del doctor.", example = "1")
        Long doctorId,

        @Schema(description = "Nombre del doctor.", example = "Valentina Ríos")
        String doctorNombre,

        @Schema(description = "Fecha y hora exacta disponible.", example = "2026-12-20T10:30:00")
        LocalDateTime fechaHora
) {
    public static OpcionDisponibleDTO fromDomain(SlotDisponible slotDisponible) {
        return new OpcionDisponibleDTO(
                slotDisponible.doctorId(),
                slotDisponible.doctorNombre(),
                slotDisponible.fechaHora()
        );
    }
}
