package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.DoctorConEspecialidades;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Datos públicos de un doctor")
public record DoctorPublicoResponseDTO (
        @Schema(description = "Identificador único del doctor.", example="1")
        Long id,

        @Schema(description = "Nombre completo del doctor.", example="Valentina Ríos")
        String nombre,

        @Schema(description = "Especialidades que ofrece el doctor." ,
                example = "[{\"id\":1, \"nombre\":\"Dermatología\", \"descripcion\"" +
                        ":\"Diagnóstico y tratamiento de afecciones de la piel, cabello y uñas.\"}]")
        List<EspecialidadResponseDTO> especialidades
){
    public static DoctorPublicoResponseDTO fromDomain(DoctorConEspecialidades doctorConEspecialidades) {
        Doctor doctor = doctorConEspecialidades.doctor();
        List<EspecialidadResponseDTO> especialidades   = doctorConEspecialidades.especialidades().stream()
                .map(EspecialidadResponseDTO::fromEntity)
                .toList();

        return new DoctorPublicoResponseDTO(
                doctor.getId(),
                doctor.getNombre(),
                especialidades
        );
    }
}
