package com.krisbelgv.consultorio.usuario.internal.exception;

public class UsuarioNoEncontradoException extends RuntimeException {

    public UsuarioNoEncontradoException(Long id) {
        super("No se encontró un usuario con ID: " + id);
    }

    public UsuarioNoEncontradoException(String correo) {
        super("Usuario no encontrado con correo: " + correo);
    }
}
