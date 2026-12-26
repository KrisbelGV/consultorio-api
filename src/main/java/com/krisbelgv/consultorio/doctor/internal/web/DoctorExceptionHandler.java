package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.internal.exception.*;
import com.krisbelgv.consultorio.shared.ErrorType;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.krisbelgv.consultorio.shared.web.ProblemDetails.crearProblema;

@Order(1)
@RestControllerAdvice(basePackages = "com.krisbelgv.consultorio.doctor")
public class DoctorExceptionHandler {

    @ExceptionHandler(DoctorNoEncontradoException.class)
    public ProblemDetail handleDoctorNoEncontrado(DoctorNoEncontradoException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Doctor no encontrado",
                ErrorType.DOCTOR_NO_ENCONTRADO);
        problema.setProperty("doctorId", ex.getId());
        return problema;
    }

    @ExceptionHandler(EspecialidadNoEncontradaException.class)
    public ProblemDetail handleEspecialidadNoEncontrada(EspecialidadNoEncontradaException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Especialidad no encontrada",
                ErrorType.ESPECIALIDAD_NO_ENCONTRADA);
        problema.setProperty("especialidadIds", ex.getIds());
        return problema;
    }

    @ExceptionHandler(HorarioNoEncontradoException.class)
    public ProblemDetail handleHorarioNoEncontrado(HorarioNoEncontradoException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Horario no encontrado",
                ErrorType.HORARIO_NO_ENCONTRADO);
        problema.setProperty("horarioId", ex.getId());
        return problema;
    }

    @ExceptionHandler(DiaNoPermitidoException.class)
    public ProblemDetail handleDiaNoPermitido(DiaNoPermitidoException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), "Día no permitido",
                ErrorType.DIA_NO_PERMITIDO);
        problema.setProperty("diaSemana", ex.getDiaSemana());
        return problema;
    }

    @ExceptionHandler(DuracionHorarioInvalidaException.class)
    public ProblemDetail handleDuracionHorarioInvalida(DuracionHorarioInvalidaException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), "Duración del horario inválida",
                ErrorType.DURACION_HORARIO_INVALIDA);
        problema.setProperty("horaInicio", ex.getHoraInicio());
        problema.setProperty("horaFin", ex.getHoraFin());
        problema.setProperty("duracionMinima", ex.getDuracionMinima());
        return problema;
    }

    @ExceptionHandler(HorarioFueraDeRangoException.class)
    public ProblemDetail handleHorarioFueraDeRango(HorarioFueraDeRangoException ex){
        ProblemDetail problema = crearProblema(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), "Horario fuera de rango",
                ErrorType.HORARIO_FUERA_DE_RANGO);
        problema.setProperty("horaInicio", ex.getHoraInicio());
        problema.setProperty("horaFin", ex.getHoraFin());
        problema.setProperty("apertura", ex.getApertura());
        problema.setProperty("cierre", ex.getCierre());
        return problema;
    }

    @ExceptionHandler(ConflictoHorarioException.class)
    public ProblemDetail handleConflictoHorario(ConflictoHorarioException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.CONFLICT, ex.getMessage(), "Conflicto de horario",
                ErrorType.CONFLICTO_HORARIO);
        problema.setProperty("diaSemana", ex.getDiaSemana());
        problema.setProperty("horaInicio", ex.getHoraInicio());
        problema.setProperty("horaFin", ex.getHoraFin());
        return problema;
    }
}
