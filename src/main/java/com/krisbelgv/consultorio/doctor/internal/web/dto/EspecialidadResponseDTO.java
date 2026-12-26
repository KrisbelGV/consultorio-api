package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.Especialidad;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de una especialidad devueltos por la API.")
public record EspecialidadResponseDTO (
        @Schema(description = "Identificador único de la especialidad.", example = "1")
        Long id,

        @Schema(description = "Nombre de la especialidad.", example = "Dermatología")
        String nombre,

        @Schema(description = "Descripción de la especialidad.", example = "Diagnóstico y tratamiento de " +
                "afecciones de la piel, cabello y uñas.")
        String descripcion
) {
    public static EspecialidadResponseDTO fromEntity(Especialidad especialidad) {
        return new EspecialidadResponseDTO(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getDescripcion()
        );
    }
}
