package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.commands.ActualizarDoctorCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(description = "Datos necesarios para actualizar un doctor.")
public record DoctorUpdateRequestDTO (

        @Schema(description = "Nombre completo del doctor", example = "Valentina Ríos")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Schema(description = "Correo electrónico de contacto del doctor.",
                example = "valentina.rios@consultorio.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El formato del correo no es válido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String correo,

        @Schema(description = "Teléfono de contacto.", example = "+58 412 1234567")
        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
        String telefono,

        @Schema(description = "Número de matrícula profesional.", example = "MPPS-12345")
        @NotBlank(message = "La matrícula es obligatoria")
        @Size(max = 30, message = "La matrícula no puede superar los 30 caracteres")
        String matricula,

        @Schema(description = "Estado del doctor; true si puede atender, false si no", example = "true")
        @NotNull(message = "El estado de activo es obligatorio")
        Boolean activo,

        @Schema(description = "IDs de especialidad; si se omite se eliminan todas las especialidades.",
                example = "[1, 2]")
        @Valid
        List<@NotNull @Positive(message = "El ID de especialidad debe ser un número positivo") Long> especialidadIds
) {
    public ActualizarDoctorCommand toCommand() {
        return new ActualizarDoctorCommand(
                nombre,
                correo,
                telefono,
                matricula,
                activo,
                especialidadIds
        );
    }
}
