package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.doctor.commands.ActualizarHorarioCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalTime;

@Schema(description = "Datos necesarios para actualizar un horario de atención.")
public record HorarioUpdateRequestDTO(

        @Schema(description = "ID del doctor al que le pertenece el horario", example = "1")
        @NotNull(message = "El ID del doctor es obligatorio")
        @Positive(message = "El ID del doctor debe ser un número positivo")
        Long doctorId,

        @Schema(description = "Día de la semana; debe estar entre los días permitidos por el consultorio.",
                example = "LUNES")
        @NotNull(message = "El día de la semana es obligatorio")
        DiaSemana diaSemana,

        @Schema(description = "Hora de inicio; debe cumplir con las reglas del consultorio (duración mínima " +
                "y rango de apertura).", example = "08:00")
        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin; debe ser posterior a la hora de inicio.", example = "12:00")
        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin
) {
    @AssertTrue(message = "La hora de inicio debe ser anterior a la hora de fin")
    public boolean isRangoHorarioValido(){
        return horaInicio != null && horaFin != null && horaInicio.isBefore(horaFin);
    }

    public ActualizarHorarioCommand toCommand() {
        return new ActualizarHorarioCommand(
                doctorId,
                diaSemana,
                horaInicio,
                horaFin
        );
    }
}
