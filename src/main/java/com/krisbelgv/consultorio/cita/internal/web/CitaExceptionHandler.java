package com.krisbelgv.consultorio.cita.internal.web;

import com.krisbelgv.consultorio.cita.internal.exception.*;
import com.krisbelgv.consultorio.shared.ErrorType;
import com.krisbelgv.consultorio.shared.web.exception.FechaFueraDeRangoException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.krisbelgv.consultorio.shared.web.ProblemDetails.crearProblema;

@Order(1)
@RestControllerAdvice(basePackages = "com.krisbelgv.consultorio.cita")
public class CitaExceptionHandler {

    @ExceptionHandler(CitaNoPerteneceAlUsuarioException.class)
    public ProblemDetail handleCitaNoPerteneceAlUsuario(CitaNoPerteneceAlUsuarioException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                "Cita no pertenece al usuario",
                ErrorType.CITA_NO_PERTENECE_AL_USUARIO
        );
        problema.setProperty("citaId", ex.getId());
        return problema;
    }

    @ExceptionHandler(CitaNoEncontradaException.class)
    public ProblemDetail handleCitaNoEncontrada(CitaNoEncontradaException ex) {
         ProblemDetail problema = crearProblema(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                "Cita no encontrada",
                ErrorType.CITA_NO_ENCONTRADA
        );
        problema.setProperty("citaId", ex.getId());
        return problema;
    }

    @ExceptionHandler(CitaDoctorNoEncontradoException.class)
    public ProblemDetail handleCitaDoctorNoEncontrado(CitaDoctorNoEncontradoException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Doctor no encontrado",
                ErrorType.DOCTOR_NO_ENCONTRADO);
        problema.setProperty("doctorId", ex.getId());
        return problema;
    }

    @ExceptionHandler(CitaEspecialidadNoEncontradaException.class)
    public ProblemDetail handleCitaEspecialidadNoEncontrada(CitaEspecialidadNoEncontradaException ex) {
        ProblemDetail problema = crearProblema(HttpStatus.NOT_FOUND, ex.getMessage(), "Especialidad no encontrada",
                ErrorType.ESPECIALIDAD_NO_ENCONTRADA);
        problema.setProperty("especialidadIds", ex.getIds());
        return problema;
    }

    @ExceptionHandler(HorarioNoDisponibleException.class)
    public ProblemDetail handleHorarioNoDisponible(HorarioNoDisponibleException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                "Horario ocupado",
                ErrorType.HORARIO_NO_DISPONIBLE
        );
        problema.setProperty("fechaHora", ex.getFechaHora());
        return problema;
    }

    @ExceptionHandler(CitaYaCanceladaException.class)
    public ProblemDetail handleCitaYaCancelada(CitaYaCanceladaException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                "Cita ya cancelada",
                ErrorType.CITA_YA_CANCELADA
        );
        problema.setProperty("citaId", ex.getId());
        return problema;
    }

    @ExceptionHandler(DoctorNoDisponibleException.class)
    public ProblemDetail handleDoctorNoDisponible(DoctorNoDisponibleException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(),
                "Doctor no disponible",
                ErrorType.DOCTOR_NO_DISPONIBLE
        );
        problema.setProperty("doctorId", ex.getDoctorId());
        return problema;
    }

    @ExceptionHandler(DoctorFueraDeHorarioException.class)
    public ProblemDetail handleDoctorFueraDeHorario(DoctorFueraDeHorarioException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(),
                "Doctor fuera de horario",
                ErrorType.DOCTOR_FUERA_DE_HORARIO
        );
        problema.setProperty("doctorId", ex.getId());
        return problema;
    }

    @ExceptionHandler(EspecialidadNoCoincideException.class)
    public ProblemDetail handleEspecialidadNoCoincide(EspecialidadNoCoincideException ex) {
        ProblemDetail problema = crearProblema(
                HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(),
                "Especialidad incorrecta",
                ErrorType.ESPECIALIDAD_NO_COINCIDE
        );
        problema.setProperty("doctorId", ex.getDoctorId());
        problema.setProperty("especialidadId", ex.getEspecialidadId());
        return problema;
    }

    @ExceptionHandler(FechaFueraDeRangoException.class)
    public ProblemDetail handleFechaFueraDeRango(FechaFueraDeRangoException ex) {
        return crearProblema(
                HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(),
                "Fecha fuera de rango",
                ErrorType.FECHA_FUERA_DE_RANGO
        );
    }
}
