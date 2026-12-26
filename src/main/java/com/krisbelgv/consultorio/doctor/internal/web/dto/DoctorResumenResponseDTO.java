package com.krisbelgv.consultorio.doctor.internal.web.dto;

import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.DoctorConEspecialidades;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Datos del doctor devueltos por la API excluyendo sus especialidades.")
public record DoctorResumenResponseDTO(
        @Schema(description = "Identificador único del doctor.", example = "1")
        Long id,

        @Schema(description = "Nombre completo del doctor.", example = "Valentina Ríos")
        String nombre,

        @Schema(description = "Correo electrónico de contacto.", example = "valentina.rios@consultorio.com")
        String correo,

        @Schema(description = "Teléfono de contacto.", example = "+58 412 1234567")
        String telefono,

        @Schema(description = "Número de matrícula profesional.", example = "MPPS-12345")
        String matricula,

        @Schema(description = "Fecha de incorporación del doctor.", example = "2026-12-01")
        LocalDate fechaIngreso,

        @Schema(description = "Estado del doctor; se asigna como verdadero al crear.", example = "true")
        boolean activo
) {
    public static DoctorResumenResponseDTO fromEntity(Doctor doctor){
        return new DoctorResumenResponseDTO(
                doctor.getId(),
                doctor.getNombre(),
                doctor.getCorreo(),
                doctor.getTelefono(),
                doctor.getMatricula(),
                doctor.getFechaIngreso(),
                doctor.isActivo()
        );
    }
}