package com.krisbelgv.consultorio.usuario.commands;

public record FiltrarUsuariosCommand(
        String nombre,
        String correo
) {
}
