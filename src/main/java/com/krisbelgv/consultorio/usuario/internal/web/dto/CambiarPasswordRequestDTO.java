package com.krisbelgv.consultorio.usuario.internal.web.dto;

import com.krisbelgv.consultorio.usuario.commands.CambiarPasswordCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para cambiar el password de un usuario.")
public record CambiarPasswordRequestDTO (
        @Schema(description = "Password actual del usuario.", example = "Secreta123")
        @NotBlank(message = "El password actual es obligatorio")
        String passwordActual,

        @Schema(description = "Nuevo password del usuario (8 a 72 caracteres).", example = "NuevaClave456")
        @NotBlank(message = "El password nuevo es obligatorio")
        @Size(min = 8, max = 72, message = "El password debe tener entre 8 y 72 caracteres")
        String passwordNueva
) {
        public CambiarPasswordCommand toCommand() {
                return new CambiarPasswordCommand(
                        passwordActual,
                        passwordNueva
                );
        }
}
