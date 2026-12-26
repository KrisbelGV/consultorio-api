package com.krisbelgv.consultorio.usuario.internal.web.dto;

import com.krisbelgv.consultorio.usuario.commands.CrearUsuarioCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para registrar un usuario.")
public record UsuarioRequestDTO (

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
        String ci,

        @Schema(description = "Password del usuario.", example = "Secreta123")
        @NotBlank(message = "El password es obligatorio")
        @Size(min = 8, max=72, message = "El password debe tener entre 8 y 72 caracteres")
        String password
){
    public CrearUsuarioCommand toCommand() {
        return new CrearUsuarioCommand(
                nombre,
                correo,
                telefono,
                ci,
                password
        );
    }
}
