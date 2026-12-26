package com.krisbelgv.consultorio.usuario.internal.web;

import com.krisbelgv.consultorio.shared.web.dto.PaginaResponse;
import com.krisbelgv.consultorio.usuario.Usuario;
import com.krisbelgv.consultorio.usuario.commands.ActualizarUsuarioCommand;
import com.krisbelgv.consultorio.usuario.commands.CambiarPasswordCommand;
import com.krisbelgv.consultorio.usuario.commands.CrearUsuarioCommand;
import com.krisbelgv.consultorio.usuario.commands.FiltrarUsuariosCommand;
import com.krisbelgv.consultorio.usuario.internal.service.UsuarioService;
import com.krisbelgv.consultorio.usuario.internal.web.dto.CambiarPasswordRequestDTO;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioRequestDTO;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioResponseDTO;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioUpdateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Usuarios", description = "Operaciones para la gestión de usuarios del consultorio")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Registrar un usuario",
            description = "Registra un nuevo usuario en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con datos existentes (correo o CI duplicados).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crearUsuario(@Valid @RequestBody UsuarioRequestDTO request){
        CrearUsuarioCommand comando = request.toCommand();
        Usuario usuarioGuardado = usuarioService.crearUsuario(comando);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(usuarioGuardado.getId())
                .toUri();

        return ResponseEntity.created(location).body(UsuarioResponseDTO.fromEntity(usuarioGuardado));
    }

    @Operation(
            summary = "Paginar usuarios",
            description = "Devuelve una página de usuarios registrados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de usuarios."),
                    @ApiResponse(responseCode = "400", description = "Parámetros de paginación inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public PaginaResponse<UsuarioResponseDTO> listarUsuarios(
            @Parameter(description = "Nombre del usuario (búsqueda parcial).", example = "Maria")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Correo del usuario (búsqueda parcial).", example = "maria@")
            @RequestParam(required = false) String correo,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable){
        FiltrarUsuariosCommand filtro = new FiltrarUsuariosCommand(nombre, correo);
        Page<Usuario> pagina = usuarioService.paginarUsuarios(filtro, pageable);
        return PaginaResponse.fromPage(pagina, UsuarioResponseDTO::fromEntity);
    }

    @Operation(
            summary = "Obtener usuario por ID",
            description = "Devuelve un usuario específico.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")
    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarUsuario(@PathVariable Long id){
        Usuario usuario = usuarioService.buscarUsuario(id);
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza los datos personales de un usuario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con datos existentes (correo o CI duplicados).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UsuarioResponseDTO actualizarUsuario(@PathVariable Long id,
                                                @Valid @RequestBody UsuarioUpdateRequestDTO request){
        ActualizarUsuarioCommand comando = request.toCommand();
        Usuario usuario = usuarioService.actualizarUsuario(id, comando);
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @Operation(
            summary = "Cambiar password",
            description = "Cambia el password de un usuario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Password actualizado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "El password actual no es correcto.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")
    @PatchMapping("/{id}/password")
    public UsuarioResponseDTO cambiarPassword(@PathVariable Long id,
                                                @Valid @RequestBody CambiarPasswordRequestDTO request) {
        CambiarPasswordCommand comando = request.toCommand();
        Usuario usuario = usuarioService.cambiarPassword(id, comando);
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario del sistema.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "El usuario está en uso (tiene citas asociadas).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id){
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}