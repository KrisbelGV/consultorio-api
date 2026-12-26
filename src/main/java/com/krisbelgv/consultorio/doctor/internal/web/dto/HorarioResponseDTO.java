package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.doctor.Horario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = "Datos de un horario de atención devueltos por la API.")
public record HorarioResponseDTO (

        @Schema(description = "Identificador único del horario.", example = "1")
        Long id,

        @Schema(description = "ID del doctor al que pertenece el horario.", example = "1")
        Long doctorId,

        @Schema(description = "Nombre del doctor.", example = "Valentina Ríos")
        String doctorNombre,

        @Schema(description = "Día de la semana del horario.", example = "LUNES")
        DiaSemana diaSemana,

        @Schema(description = "Hora de inicio del horario.", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin del horario.", example = "12:00")
        LocalTime horaFin
) {
    public static HorarioResponseDTO fromEntity(Horario horario){
        return new HorarioResponseDTO(
                horario.getId(),
                horario.getDoctor().getId(),
                horario.getDoctor().getNombre(),
                horario.getDiaSemana(),
                horario.getHoraInicio(),
                horario.getHoraFin()
        );
    }
}
