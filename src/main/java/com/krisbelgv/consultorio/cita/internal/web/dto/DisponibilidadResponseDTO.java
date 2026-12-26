package com.krisbelgv.consultorio.cita.internal.web.dto;

import com.krisbelgv.consultorio.cita.ResultadoDisponibilidad;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Resultado de la búsqueda de disponibilidad.")
public record DisponibilidadResponseDTO (
        @Schema(description = "Lista de opciones de horarios disponibles.")
        List<OpcionDisponibleDTO> opciones,
        @Schema(description = "Cursor para la siguiente página (si aplica).", example = "2026-12-20T11:00:00")
        LocalDateTime siguienteCursor
) {
    public static DisponibilidadResponseDTO fromDomain(ResultadoDisponibilidad resultado) {
        List<OpcionDisponibleDTO> opcionesWeb = resultado.opciones().stream()
                .map(OpcionDisponibleDTO::fromDomain)
                .toList();
        return new DisponibilidadResponseDTO(
                opcionesWeb,
                resultado.siguienteCursor()
        );
    }
}
