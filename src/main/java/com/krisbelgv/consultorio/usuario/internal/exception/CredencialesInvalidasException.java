package com.krisbelgv.consultorio.usuario.internal.exception;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Usuario o password incorrectos.");
    }
}
