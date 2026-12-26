package com.krisbelgv.consultorio.doctor.internal.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Datos para cambiar el estado activo de un doctor.")
public record DoctorActivoRequestDTO (
        @Schema(description = "Nuevo estado del doctor; true si puede atender, false si no", example = "true")
        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {
}
