package com.krisbelgv.consultorio.usuario.commands;

public record CambiarPasswordCommand (
        String passwordActual,
        String passwordNueva
) {
}
