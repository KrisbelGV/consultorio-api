package com.krisbelgv.consultorio.cita.internal.web.dto;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.cita.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos de una cita agendada devueltos por la API.")
public record CitaResponseDTO(
        @Schema(description = "ID de la cita.", example = "10")
        Long id,

        @Schema(description = "ID del usuario que reservó.", example = "3")
        Long usuarioId,

        @Schema(description = "Nombre del usuario.", example = "María López")
        String usuarioNombre,

        @Schema(description = "ID del doctor.", example = "1")
        Long doctorId,

        @Schema(description = "Nombre del doctor.", example = "Valentina Ríos")
        String doctorNombre,

        @Schema(description = "ID de la especialidad (si aplica).", example = "2")
        Long especialidadId,

        @Schema(description = "Nombre de la especialidad (si aplica).", example = "Nutrición")
        String especialidadNombre,

        @Schema(description = "Fecha y hora de la cita.", example = "2026-12-20T10:30:00")
        LocalDateTime fechaHora,

        @Schema(description = "Motivo de la consulta.", example = "Revisión general")
        String motivo,

        @Schema(description = "Estado actual de la cita.", example = "PROGRAMADA")
        EstadoCita estado
) {
    public static CitaResponseDTO fromEntity(Cita cita) {
        return new CitaResponseDTO(
                cita.getId(),
                cita.getUsuario().getId(),
                cita.getUsuario().getNombre(),
                cita.getDoctor().getId(),
                cita.getDoctor().getNombre(),
                cita.getEspecialidad() != null
                        ? cita.getEspecialidad().getId()
                        : null,
                cita.getEspecialidad() != null
                        ? cita.getEspecialidad().getNombre()
                        : null,
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getEstado()
        );
    }
}
