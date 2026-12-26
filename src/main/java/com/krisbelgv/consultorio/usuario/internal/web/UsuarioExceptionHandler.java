package com.krisbelgv.consultorio.usuario.internal.web;

import com.krisbelgv.consultorio.shared.ErrorType;
import com.krisbelgv.consultorio.usuario.internal.exception.CredencialesInvalidasException;
import com.krisbelgv.consultorio.usuario.internal.exception.UsuarioNoEncontradoException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.krisbelgv.consultorio.shared.web.ProblemDetails.crearProblema;

@Order(1)
@RestControllerAdvice(basePackages = "com.krisbelgv.consultorio.usuario")
public class UsuarioExceptionHandler {
    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ProblemDetail handleUsuarioNoEncontrado(UsuarioNoEncontradoException ex) {
        return crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Usuario no encontrado",
                ErrorType.USUARIO_NO_ENCONTRADO);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ProblemDetail handleCredencialesInvalidas(CredencialesInvalidasException ex) {
        return crearProblema(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage(),
                "Credenciales inválidas",
                ErrorType.CREDENCIALES_INVALIDAS
        );
    }
}
