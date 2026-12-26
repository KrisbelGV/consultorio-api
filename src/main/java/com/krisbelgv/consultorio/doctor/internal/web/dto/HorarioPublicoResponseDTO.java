package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.Horario;
import com.krisbelgv.consultorio.shared.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = "Datos públicos de un horario de atención.")
public record HorarioPublicoResponseDTO (
        @Schema(description = "ID del doctor.", example = "1")
        Long doctorId,

        @Schema(description = "Nombre del doctor.", example = "Valentina Ríos")
        String doctorNombre,

        @Schema(description = "Día de la semana.", example = "LUNES")
        DiaSemana diaSemana,

        @Schema(description = "Hora de inicio.", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin.", example = "12:00")
        LocalTime horaFin
) {
    public static HorarioPublicoResponseDTO fromEntity(Horario horario) {
        return new HorarioPublicoResponseDTO(
            horario.getDoctor().getId(),
            horario.getDoctor().getNombre(),
            horario.getDiaSemana(),
            horario.getHoraInicio(),
            horario.getHoraFin()
        );
    }
}
