package com.krisbelgv.consultorio.cita.internal.web.dto;

import com.krisbelgv.consultorio.cita.commands.CrearCitaCommand;
import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.Especialidad;
import com.krisbelgv.consultorio.usuario.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Datos necesarios para agendar una cita")
public record CitaRequestDTO (
        @Schema(description = "ID del doctor a consultar.", example = "1")
        @NotNull(message = "El ID del doctor es obligatorio")
        Long doctorId,

        @Schema(description = "ID de la especialidad (opcional).", example = "2")
        Long especialidadId,

        @Schema(description = "Fecha y hora de la cita.", example = "2026-12-20T10:30:00")
        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La fecha debe ser en el futuro")
        LocalDateTime fechaHora,

        @Schema(description = "Motivo de la consulta.", example = "Revisión general")
        @Size(max = 300, message = "El motivo no puede superar los 300 caracteres")
        String motivo
) {
    public CrearCitaCommand toCommand() {
        return new CrearCitaCommand(
                doctorId,
                especialidadId,
                fechaHora,
                motivo
        );
    }
}
