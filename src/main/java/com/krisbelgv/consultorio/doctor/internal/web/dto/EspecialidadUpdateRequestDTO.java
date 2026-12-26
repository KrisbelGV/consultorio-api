package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.commands.ActualizarEspecialidadCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para actualizar una especialidad.")
public record EspecialidadUpdateRequestDTO(

        @Schema(description = "Nombre único de la especialidad", example = "Dermatología")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @Schema(description = "Descripción opcional de la especialidad.", example = "Diagnóstico y tratamiento de " +
                "afecciones de la piel, cabello y uñas.")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion
) {
    public ActualizarEspecialidadCommand toCommand() {
        return new ActualizarEspecialidadCommand(
                nombre,
                descripcion
        );
    }
}
