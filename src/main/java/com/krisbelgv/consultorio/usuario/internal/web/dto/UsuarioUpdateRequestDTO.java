package com.krisbelgv.consultorio.usuario.internal.web.dto;

import com.krisbelgv.consultorio.usuario.commands.ActualizarUsuarioCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para actualizar los datos personales de un usuario.")
public record UsuarioUpdateRequestDTO(

        @Schema(description = "Nombre completo del usuario.", example = "María López")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @Schema(description = "Correo electrónico de contacto.", example = "maria.lopez@example.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String correo,

        @Schema(description = "Teléfono de contacto.", example = "+58 412 1234567")
        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
        String telefono,

        @Schema(description = "Cédula de identidad.", example = "V-12345678")
        @NotBlank(message = "El CI es obligatorio")
        @Size(max = 15, message = "El CI no puede superar los 15 caracteres")
        String ci
){
    public ActualizarUsuarioCommand toCommand() {
        return new ActualizarUsuarioCommand(
                nombre,
                correo,
                telefono,
                ci
        );
    }
}
