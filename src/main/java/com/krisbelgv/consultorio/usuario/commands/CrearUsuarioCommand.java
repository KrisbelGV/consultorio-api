package com.krisbelgv.consultorio.usuario.commands;

public record CrearUsuarioCommand (
        String nombre,
        String correo,
        String telefono,
        String ci,
        String password
) {
}
