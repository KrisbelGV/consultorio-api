package com.krisbelgv.consultorio.usuario.commands;

public record ActualizarUsuarioCommand (
        String nombre,
        String correo,
        String telefono,
        String ci
) {
}
