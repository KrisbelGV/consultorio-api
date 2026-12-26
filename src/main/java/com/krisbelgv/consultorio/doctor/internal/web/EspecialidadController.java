package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.Especialidad;
import com.krisbelgv.consultorio.doctor.commands.ActualizarEspecialidadCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearEspecialidadCommand;
import com.krisbelgv.consultorio.doctor.commands.FiltrarEspecialidadesCommand;
import com.krisbelgv.consultorio.doctor.internal.service.EspecialidadService;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadResponseDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadUpdateRequestDTO;
import com.krisbelgv.consultorio.shared.web.dto.PaginaResponse;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Especialidades", description = "Operaciones para la gestión del catálogo de especialidades.")
@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    public EspecialidadController(EspecialidadService especialidadService) {
        this.especialidadService = especialidadService;
    }

    @Operation(
            summary = "Crear una especialidad",
            description = "Registra una especialidad en el catálogo.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Especialidad creada correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Ya existe una especialidad con ese nombre.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping
    public ResponseEntity<EspecialidadResponseDTO> crearEspecialidad(@Valid @RequestBody EspecialidadRequestDTO request) {
        CrearEspecialidadCommand comando = request.toCommand();
        Especialidad especialidadGuardada = especialidadService.crearEspecialidad(comando);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(especialidadGuardada.getId())
                .toUri();
        return ResponseEntity.created(location).body(EspecialidadResponseDTO.fromEntity(especialidadGuardada));
    }

    @Operation(
            summary = "Paginar especialidades",
            description = "Devuelve una página con especialidades.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Listado de especialidades."),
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
    @GetMapping
    public PaginaResponse<EspecialidadResponseDTO> paginarEspecialidades(
            @Parameter(description = "Nombre de la especialidad (búsqueda parcial).", example = "Derma")
            @RequestParam(required = false) String nombre,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        FiltrarEspecialidadesCommand filtro = new FiltrarEspecialidadesCommand(nombre);
        Page<Especialidad> pagina = especialidadService.paginarEspecialidades(filtro, pageable);
        return PaginaResponse.fromPage(pagina, EspecialidadResponseDTO::fromEntity);
    }

    @Operation(
            summary = "Obtener especialidad por ID",
            description = "Devuelve una especialidad específica.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Especialidad encontrada."),
                    @ApiResponse(responseCode = "404", description = "Especialidad no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/{id}")
    public EspecialidadResponseDTO buscarEspecialidad(@PathVariable Long id) {
        Especialidad especialidad = especialidadService.buscarEspecialidad(id);
        return EspecialidadResponseDTO.fromEntity(especialidad);
    }

    @Operation(
            summary = "Actualizar especialidad",
            description = "Actualiza el nombre y la descripción de una especialidad.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Especialidad actualizada correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Especialidad no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Ya existe una especialidad con ese nombre.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PutMapping("/{id}")
    public EspecialidadResponseDTO actualizarEspecialidad(@PathVariable Long id,
                                                          @Valid @RequestBody EspecialidadUpdateRequestDTO request) {
        ActualizarEspecialidadCommand comando = request.toCommand();
        Especialidad especialidadActualizada = especialidadService.actualizarEspecialidad(id, comando);
        return EspecialidadResponseDTO.fromEntity(especialidadActualizada);
    }

    @Operation(
            summary = "Eliminar especialidad",
            description = "Elimina una especialidad del catálogo.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Especialidad eliminada correctamente."),
                    @ApiResponse(responseCode = "404", description = "Especialidad no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "La especialidad está asociada a uno o más doctores.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEspecialidad(@PathVariable Long id) {
        especialidadService.eliminarEspecialidad(id);
        return ResponseEntity.noContent().build();
    }
}
