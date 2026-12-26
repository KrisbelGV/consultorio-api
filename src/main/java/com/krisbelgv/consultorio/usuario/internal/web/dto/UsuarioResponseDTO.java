package com.krisbelgv.consultorio.usuario.internal.web.dto;

import com.krisbelgv.consultorio.usuario.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un usuario devueltos por la API.")
public record UsuarioResponseDTO(

        @Schema(description = "Identificador único del usuario.", example = "1")
        Long id,

        @Schema(description = "Nombre completo del usuario.", example = "María López")
        String nombre,

        @Schema(description = "Correo electrónico de contacto.", example = "maria.lopez@example.com")
        String correo,

        @Schema(description = "Teléfono de contacto.", example = "+58 412 1234567")
        String telefono,

        @Schema(description = "Cédula de identidad.", example = "V-12345678")
        String ci
) {
    public static UsuarioResponseDTO fromEntity(Usuario usuario){
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getCi()
        );
    }
}
