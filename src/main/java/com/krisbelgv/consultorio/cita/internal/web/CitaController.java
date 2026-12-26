package com.krisbelgv.consultorio.cita.internal.web;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.cita.EstadoCita;
import com.krisbelgv.consultorio.cita.ResultadoDisponibilidad;
import com.krisbelgv.consultorio.cita.commands.ConsultarDisponibilidadCommand;
import com.krisbelgv.consultorio.cita.commands.CrearCitaCommand;
import com.krisbelgv.consultorio.cita.commands.FiltrarCitasCommand;
import com.krisbelgv.consultorio.cita.internal.service.CitaService;
import com.krisbelgv.consultorio.cita.internal.web.dto.CitaRequestDTO;
import com.krisbelgv.consultorio.cita.internal.web.dto.CitaResponseDTO;
import com.krisbelgv.consultorio.cita.internal.web.dto.DisponibilidadResponseDTO;
import com.krisbelgv.consultorio.cita.internal.web.dto.ReprogramarCitaRequestDTO;
import com.krisbelgv.consultorio.shared.web.FechaValidador;
import com.krisbelgv.consultorio.shared.web.dto.PaginaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@Tag(name = "Citas", description = "Operaciones para la gestión de citas y disponibilidad.")
@Validated
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;
    private final FechaValidador fechaValidador;

    public CitaController(CitaService citaService, FechaValidador fechaValidador) {
        this.citaService = citaService;
        this.fechaValidador = fechaValidador;
    }

    @Operation(
            summary = "Agendar una cita",
            description = "Registra una nueva cita para el usuario autenticado.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Cita agendada correctamente."),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "El horario seleccionado está ocupado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "422", description = "El doctor no está disponible o no ofrece " +
                            "la especialidad.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping
    public ResponseEntity<CitaResponseDTO> crearCita(@Valid @RequestBody CitaRequestDTO request) {
        CrearCitaCommand comando = request.toCommand();
        Cita cita = citaService.crearCita(comando);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cita.getId())
                .toUri();
        return ResponseEntity.created(location).body(CitaResponseDTO.fromEntity(cita));
    }

    @Operation(
            summary = "Consultar disponibilidad",
            description = "Devuelve las próximas opciones de horarios disponibles según los filtros opcionales.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Lista de opciones disponibles."),
                    @ApiResponse(responseCode = "400", description = "Parámetros de búsqueda inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Especialidad o doctor no encontrados.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "422", description = "Fecha fuera de rango.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/disponibilidad")
    public DisponibilidadResponseDTO consultarDisponibilidad(
            @Parameter(description = "ID del doctor (opcional)", example = "1")
            @RequestParam(required = false) Long doctorId,
            @Parameter(description = "ID de la especialidad (opcional)", example = "2")
            @RequestParam(required = false) Long especialidadId,
            @Parameter(description = "Límite de opciones a devolver", example = "5")
            @RequestParam(defaultValue = "5") @Max(value = 50, message = "El límite de opciones no puede superar 50") int limiteOpciones,
            @Parameter(description = "Fecha exacta (YYYY-MM-DD).", example = "2027-01-04")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Fecha inicial de búsqueda (YYYY-MM-DD)", example = "2027-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final de búsqueda (YYYY-MM-DD)", example = "2027-01-15")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        fechaValidador.validarRangoFechas(fecha, desde, hasta);
        ConsultarDisponibilidadCommand comando = new ConsultarDisponibilidadCommand(
                doctorId, especialidadId, limiteOpciones, fecha, desde, hasta);
        ResultadoDisponibilidad resultado = citaService.consultarDisponibilidad(comando);
        return DisponibilidadResponseDTO.fromDomain(resultado);
    }

    @Operation(
            summary = "Paginar citas del usuario",
            description = "Devuelve una página de citas pertenecientes al usuario autenticado.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de citas."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping
    public PaginaResponse<CitaResponseDTO> paginarCitas(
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
        Page<Cita> pagina = citaService.paginarCitas(filtro, pageable);
        return PaginaResponse.fromPage(pagina, CitaResponseDTO::fromEntity);
    }

    @Operation(
            summary = "Reprogramar una cita",
            description = "Cambiar la fecha y hora de una cita.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Cita reprogramada correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes permiso para reprogramar esta cita.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Cita no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "El horario seleccionado está ocupado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "422", description = "El doctor no está disponible.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PatchMapping("/{id}/reprogramar")
    public CitaResponseDTO reprogramarCita(
            @PathVariable Long id, @Valid @RequestBody ReprogramarCitaRequestDTO request) {
        Cita cita = citaService.reprogramarCita(id, request.nuevaFechaHora());
        return CitaResponseDTO.fromEntity(cita);
    }

    @Operation(
            summary = "Cancelar una cita",
            description = "Cancela una cita agendada.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Cita cancelada correctamente."),
                    @ApiResponse(responseCode = "401", description = "No autenticado. Se requieren credenciales válidas.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "403", description = "No tienes permiso para cancelar esta cita.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Cita no encontrada.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PatchMapping("/{id}/cancelar")
    public CitaResponseDTO cancelarCita(@PathVariable Long id) {
        Cita cita = citaService.cancelarCita(id);
        return CitaResponseDTO.fromEntity(cita);
    }
}
