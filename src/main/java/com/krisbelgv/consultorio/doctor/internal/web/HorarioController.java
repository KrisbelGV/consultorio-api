package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.Horario;
import com.krisbelgv.consultorio.doctor.commands.ActualizarHorarioCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearHorarioCommand;
import com.krisbelgv.consultorio.doctor.commands.FiltrarHorariosCommand;
import com.krisbelgv.consultorio.doctor.internal.service.HorarioService;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioResponseDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioUpdateRequestDTO;
import com.krisbelgv.consultorio.shared.DiaSemana;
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

@Tag(name = "Horarios", description = "Operaciones para la gestión de horarios de atención de los doctores.")
@RestController
@RequestMapping("/api/horarios")
public class HorarioController {

    private final HorarioService horarioService;

    public HorarioController(HorarioService horarioService){
        this.horarioService = horarioService;
    }

    @Operation(
            summary = "Crear un horario",
            description = "Registra un horario de atención para un doctor.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Horario creado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con otro horario existente.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "422", description = "El horario no cumple las reglas del consultorio.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping
    public ResponseEntity<HorarioResponseDTO> crearHorario(@Valid @RequestBody HorarioRequestDTO request) {
        CrearHorarioCommand comando = request.toCommand();
        Horario horarioGuardado = horarioService.crearHorario(comando);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(horarioGuardado.getId())
                .toUri();
        return ResponseEntity.created(location).body(HorarioResponseDTO.fromEntity(horarioGuardado));
    }

    @Operation(
            summary = "Paginar horarios",
            description = "Devuelve una página con horarios.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de horarios."),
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
    public PaginaResponse<HorarioResponseDTO> paginarHorarios(
            @Parameter(description = "ID del doctor (opcional)", example = "1")
            @RequestParam(required = false) Long doctorId,
            @Parameter(description = "Día de la semana (opcional)", example = "LUNES")
            @RequestParam(required = false) DiaSemana diaSemana,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable){
        FiltrarHorariosCommand filtro = new FiltrarHorariosCommand(doctorId, diaSemana);
        Page<Horario> pagina = horarioService.paginarHorarios(filtro, pageable);
        return PaginaResponse.fromPage(pagina, HorarioResponseDTO::fromEntity);
    }

    @Operation(
            summary = "Obtener horario por Id",
            description = "Devuelve un horario específico.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Horario encontrado."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Horario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/{id}")
    public HorarioResponseDTO buscarHorario(@PathVariable Long id){
        Horario horario = horarioService.buscarHorario(id);
        return HorarioResponseDTO.fromEntity(horario);
    }

    @Operation(
            summary = "Actualizar horario",
            description = "Actualiza un horario de atención.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Horario actualizado correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Horario o doctor no encontrados.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflicto con otro horario existente.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "422", description = "El horario no cumple las reglas del consultorio.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PutMapping("/{id}")
    public HorarioResponseDTO actualizarHorario(@PathVariable Long id, @Valid @RequestBody HorarioUpdateRequestDTO request){
        ActualizarHorarioCommand comando = request.toCommand();
        Horario horarioActualizado = horarioService.actualizarHorario(id, comando);
        return HorarioResponseDTO.fromEntity(horarioActualizado);
    }

    @Operation(
            summary = "Eliminar horario",
            description = "Elimina un horario.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Horario eliminado correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Horario no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarHorario(@PathVariable Long id) {
        horarioService.eliminarHorario(id);
        return ResponseEntity.noContent().build();
    }
}
