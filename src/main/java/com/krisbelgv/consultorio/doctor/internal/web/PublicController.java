package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.DoctorConEspecialidades;
import com.krisbelgv.consultorio.doctor.Horario;
import com.krisbelgv.consultorio.doctor.internal.service.DoctorService;
import com.krisbelgv.consultorio.doctor.internal.service.HorarioService;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorPublicoResponseDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioPublicoResponseDTO;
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
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Público", description = "Endpoints de consulta pública del consultorio.")
@RestController
@RequestMapping("/api/publico/doctores")
class PublicController {

    private final DoctorService doctorService;
    private final HorarioService horarioService;

    public PublicController(DoctorService doctorService, HorarioService horarioService) {
        this.doctorService = doctorService;
        this.horarioService = horarioService;
    }

    @Operation(
            summary = "Paginar doctores públicos",
            description = "Devuelve una página de doctores activos con sus especialidades.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Página de doctores."),
                    @ApiResponse(responseCode = "400", description = "Parámetros de paginación inválidos.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping
    public PaginaResponse<DoctorPublicoResponseDTO> paginarDoctoresPublicos(
            @Parameter(description = "ID de la especialidad (opcional)", example = "2")
            @RequestParam(required = false) Long especialidadId,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        Page<DoctorConEspecialidades> doctores = doctorService.paginarDoctoresPublicos(especialidadId, pageable);
        return PaginaResponse.fromPage(doctores, DoctorPublicoResponseDTO::fromDomain);
    }

    @Operation(
            summary = "Obtener doctor público por ID",
            description = "Devuelve el detalle de un doctor activo con sus especialidades.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Doctor encontrado."),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/{id}")
    public DoctorPublicoResponseDTO buscarDoctor(@PathVariable Long id) {
        DoctorConEspecialidades doctorConEspecialidades = doctorService.buscarDoctorPublico(id);
        return DoctorPublicoResponseDTO.fromDomain(doctorConEspecialidades);
    }

    @Operation(
            summary = "Listar horarios públicos.",
            description = "Devuelve los horarios de atención de un doctor activo.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Horarios del doctor."),
                    @ApiResponse(responseCode = "404", description = "Doctor no encontrado.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor.",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @GetMapping("/{id}/horarios")
    public List<HorarioPublicoResponseDTO> listarHorariosPorDoctor(@PathVariable Long id) {
        List<Horario> horarios = horarioService.listarHorariosPublicos(id);
        return horarios.stream()
                .map(HorarioPublicoResponseDTO::fromEntity)
                .toList();
    }
}
