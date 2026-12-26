package com.krisbelgv.consultorio.shared.web;

import com.krisbelgv.consultorio.shared.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;

public final class ProblemDetails {

    private ProblemDetails() {}

    public static ProblemDetail crearProblema(HttpStatus status, String detail, String titulo, String tipo) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                status,
                detail);
        problema.setTitle(titulo);
        problema.setType(URI.create(ErrorType.BASE_TYPE + tipo));
        return problema;
    }

}
