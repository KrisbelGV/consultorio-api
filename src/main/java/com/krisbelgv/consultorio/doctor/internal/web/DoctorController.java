package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.DoctorConEspecialidades;
import com.krisbelgv.consultorio.doctor.commands.ActualizarDoctorCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearDoctorCommand;
import com.krisbelgv.consultorio.doctor.commands.FiltrarDoctoresCommand;
import com.krisbelgv.consultorio.doctor.internal.web.dto.*;
import com.krisbelgv.consultorio.doctor.internal.service.DoctorService;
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

@Tag(name = "Doctores", description = "Operaciones para la gestión de doctores del consultorio")
@RestController
@RequestMapping("/api/doctores")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @Operation(
            summary = "Crear un nuevo doctor",
            description = "Registra un doctor en el sistema con sus datos personales y especialidades opcionales.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Doctor creado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Alguna especialidad no existe.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con datos existentes (correo o " +
                            "matrícula duplicados).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping
    public ResponseEntity<DoctorResponseDTO> crearDoctor(@Valid @RequestBody DoctorRequestDTO request) {
        CrearDoctorCommand comando = request.toCommand();
        DoctorConEspecialidades doctorGuardado = doctorService.crearDoctor(comando);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(doctorGuardado.doctor().getId())
                .toUri();
        return ResponseEntity.created(location).body(DoctorResponseDTO.fromDomain(doctorGuardado));
    }

    @Operation(
            summary = "Paginar doctores",
            description = "Devuelve una página con doctores.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de doctores."),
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
    public PaginaResponse<DoctorResponseDTO> paginarDoctores(
            @Parameter(description = "ID de la especialidad (opcional)", example = "2")
            @RequestParam(required = false) Long especialidadId,
            @Parameter(description = "Estado activo (opcional)", example = "true")
            @RequestParam(required = false) Boolean activo,
            @Parameter(description = "Si es true, incluye las especialidades de cada doctor", example = "false")
            @RequestParam(required = false, defaultValue = "false") boolean incluirEspecialidades,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        FiltrarDoctoresCommand filtro = new FiltrarDoctoresCommand(especialidadId, activo, incluirEspecialidades);
        Page<DoctorConEspecialidades> pagina = doctorService.paginarDoctores(filtro, pageable);
        return PaginaResponse.fromPage(pagina, DoctorResponseDTO::fromDomain);
    }

    @Operation(
            summary = "Obtener doctor por ID",
            description = "Devuelve los datos del doctor junto con sus especialidades.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Doctor encontrado."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/{id}")
    public DoctorResponseDTO buscarDoctor(@PathVariable Long id) {
        DoctorConEspecialidades doctorConEspecialidades = doctorService.buscarDoctorConEspecialidades(id);
        return DoctorResponseDTO.fromDomain(doctorConEspecialidades);
    }

    @Operation(
            summary = "Actualizar doctor",
            description = "Actualiza los datos del doctor y reemplaza sus especialidades.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Doctor actualizado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Doctor o especialidad no encontrados.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con datos existentes (correo o " +
                            "matrícula duplicados).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PutMapping("/{id}")
    public DoctorResponseDTO actualizarDoctor (
            @PathVariable Long id,
            @Valid @RequestBody DoctorUpdateRequestDTO request) {
        ActualizarDoctorCommand comando = request.toCommand();
        DoctorConEspecialidades doctorActualizado = doctorService.actualizarDoctor(id, comando);
        return DoctorResponseDTO.fromDomain(doctorActualizado);
    }

    @Operation(
            summary = "Eliminar doctor",
            description = "Elimina el doctor y sus asociaciones con especialidades.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Doctor eliminado correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "El doctor está en uso (tiene horarios o " +
                            "citas asociadas).",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDoctor (@PathVariable Long id) {
        doctorService.eliminarDoctor(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Cambiar estado activo",
            description = "Activa o desactiva un doctor.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estado activo actualizado correctamente."),
                    @ApiResponse(responseCode = "400", description = "El campo activo es inválido.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PatchMapping("/{id}/activo")
    public DoctorResumenResponseDTO cambiarActivo (@PathVariable Long id, @Valid @RequestBody DoctorActivoRequestDTO request) {
        Doctor doctorActualizado = doctorService.cambiarActivo(id, request.activo());
        return DoctorResumenResponseDTO.fromEntity(doctorActualizado);
    }
}
