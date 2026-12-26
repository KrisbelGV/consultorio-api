package com.krisbelgv.consultorio.doctor.internal.exception;

import com.krisbelgv.consultorio.shared.DiaSemana;

import java.util.List;

public class DiaNoPermitidoException extends RuntimeException {

    private final DiaSemana diaSemana;
    private final List<DiaSemana> diasPermitidos;

    public DiaNoPermitidoException (DiaSemana diaSemana, List<DiaSemana> diasPermitidos) {
        super("El consultorio no atiende el día: " + diaSemana + ". Los días permitidos son: " + diasPermitidos);
        this.diaSemana = diaSemana;
        this.diasPermitidos = diasPermitidos;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public List<DiaSemana> getDiasPermitidos() {
        return diasPermitidos;
    }
}
