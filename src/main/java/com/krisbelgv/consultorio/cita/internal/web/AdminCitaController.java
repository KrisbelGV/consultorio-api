package com.krisbelgv.consultorio.cita.internal.web;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.cita.EstadoCita;
import com.krisbelgv.consultorio.cita.commands.FiltrarCitasCommand;
import com.krisbelgv.consultorio.cita.internal.service.CitaService;
import com.krisbelgv.consultorio.cita.internal.web.dto.CitaResponseDTO;
import com.krisbelgv.consultorio.shared.web.FechaValidador;
import com.krisbelgv.consultorio.shared.web.dto.PaginaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Admin - Citas", description = "Operaciones administrativas sobre todas las citas.")
@RestController
@RequestMapping("/api/admin/citas")
public class AdminCitaController {

    private final CitaService citaService;
    private final FechaValidador fechaValidador;

    public AdminCitaController(CitaService citaService, FechaValidador fechaValidador) {
        this.citaService = citaService;
        this.fechaValidador = fechaValidador;
    }

    @Operation(
            summary = "Paginar todas las citas",
            description = "Devuelve una página de citas de todos los usuarios.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de citas."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PaginaResponse<CitaResponseDTO> paginarTodasLasCitas(
            @Parameter(description = "Estado de la cita", example = "PROGRAMADA")
            @RequestParam(required = false) EstadoCita estado,
            @Parameter(description = "Fecha exacta (YYYY-MM-DD).", example = "2027-01-04")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Fecha inicial del rango (YYYY-MM-DD)", example = "2027-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final del rango (YYYY-MM-DD)", example = "2027-01-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Turno de la cita (MANANA O TARDE).", example = "MANANA")
            @RequestParam(required = false) String turno,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        fechaValidador.validarRangoFechas(fecha, desde, hasta);
        FiltrarCitasCommand filtro = new FiltrarCitasCommand(estado, fecha, desde, hasta, turno);
        Page<Cita> pagina = citaService.paginarTodasLasCitas(filtro, pageable);
        return PaginaResponse.fromPage(pagina, CitaResponseDTO::fromEntity);
    }

    @Operation(
            summary = "Completar una cita",
            description = "Marca una cita como completada. Solo administradores.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Cita completada correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere permiso de administrador.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Cita no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "La cita ya está cancelada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PatchMapping("/{id}/completar")
    @PreAuthorize("hasRole('ADMIN')")
    public CitaResponseDTO completarCita(@PathVariable Long id) {
        Cita cita = citaService.completarCita(id);
        return CitaResponseDTO.fromEntity(cita);
    }
}
