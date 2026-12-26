package com.krisbelgv.consultorio.cita.internal.event;

public record CitaCanceladaEvent(
        Long citaId,
        Long usuarioId,
        String usuarioCorreo,
        Long doctorId,
        String doctorNombre
) {
}
