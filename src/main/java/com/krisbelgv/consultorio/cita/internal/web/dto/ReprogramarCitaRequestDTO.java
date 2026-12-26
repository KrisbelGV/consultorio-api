package com.krisbelgv.consultorio.cita.internal.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Datos necesarios para reprogramar una cita.")
public record ReprogramarCitaRequestDTO(
        @Schema(description = "Nueva fecha y hora de la cita.", example = "2026-12-20T10:30:00")
        @NotNull(message = "La nueva fecha y hora son obligatorias")
        @Future(message = "La nueva fecha debe ser en el futuro")
        LocalDateTime nuevaFechaHora
) {
}
