package com.krisbelgv.consultorio.shared.web;

import com.krisbelgv.consultorio.shared.ErrorType;
import jakarta.validation.ConstraintViolationException;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.TypeMismatchException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.krisbelgv.consultorio.shared.web.ProblemDetails.crearProblema;

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException ex) {
        return crearProblema(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas o ausentes.",
                "No autenticado",
                ErrorType.NO_AUTENTICADO
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        return crearProblema(
                HttpStatus.FORBIDDEN,
                "No tienes permiso para acceder a este recurso.",
                "Acceso denegado",
                ErrorType.ACCESO_DENEGADO
        );
    }

    @Override
    @NullMarked
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errores = new LinkedHashMap<>();
        for(FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(),
                    error.getDefaultMessage() != null
                            ? error.getDefaultMessage()
                            : "Valor inválido");
        }
        ProblemDetail problema = crearProblema(
                HttpStatus.valueOf(status.value()),
                "El request tiene " + errores.size() + " campo(s) con errores",
                "Datos inválidos",
                ErrorType.DATOS_INVALIDOS
        );
        problema.setProperty("errores", errores);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    @NullMarked
    protected @Nullable ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String nombre = ex.getPropertyName();
        String valor = (ex.getValue() != null) ? ex.getValue().toString() : "desconocido";
        String tipo = (ex.getRequiredType() != null) ? ex.getRequiredType().getSimpleName() : "desconocido";
        
        String mensaje = String.format(
                "El parámetro '%s' con valor '%s' no es válido. Se esperaba un valor de tipo %s.",
                nombre, valor, tipo
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, mensaje);
        problem.setTitle("Parámetro inválido");
        problem.setType(URI.create(ErrorType.BASE_TYPE + ErrorType.DATOS_INVALIDOS));
        problem.setProperty("parametro", nombre);
        problem.setProperty("valorRecibido", valor);
        problem.setProperty("tipoEsperado", tipo);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    @NullMarked
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no se pudo leer correctamente."
        );
        problem.setTitle("Cuerpo de petición inválido");
        problem.setType(URI.create(ErrorType.BASE_TYPE + ErrorType.DATOS_INVALIDOS));
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(cv -> {
            String campo = cv.getPropertyPath().toString();
            String campoSimple = campo.contains(".") ? campo.substring(campo.lastIndexOf('.') + 1) : campo;
            errores.putIfAbsent(campoSimple, cv.getMessage());
        });

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La petición tiene " + errores.size() + " parámetro(s) con errores.");
        problem.setTitle("Parámetros inválidos");
        problem.setType(URI.create(ErrorType.BASE_TYPE + ErrorType.DATOS_INVALIDOS));
        problem.setProperty("errores", errores);
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String constraintName = extraerConstraintName(ex);
        String mensaje = (constraintName != null)
                ? CONSTRAINT_MESSAGES.getOrDefault(constraintName, "Ya existe un registro con esos datos.")
                : "Ya existe un registro con esos datos.";
        return crearProblema(
                HttpStatus.CONFLICT,
                mensaje,
                "Conflicto con datos existentes",
                ErrorType.CONFLICTO_DATOS_EXISTENTES
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        return crearProblema(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ha ocurrido un error inesperado. Contacte con el administrador.",
                "Error interno",
                ErrorType.ERROR_INTERNO);
    }

    private String extraerConstraintName(DataIntegrityViolationException ex) {
        Throwable causa = ex.getRootCause();
        if (causa instanceof org.hibernate.exception.ConstraintViolationException hibernateEx) {
            return hibernateEx.getConstraintName();
        }
        if(causa != null && causa.getMessage() != null) {
            String msg = causa.getMessage();
            Matcher m = Pattern
                    .compile("(uk_[a-z0-9_]+)", Pattern.CASE_INSENSITIVE)
                    .matcher(msg);
            if(m.find()) return m.group(1).toLowerCase();
        }
        return null;
    }

    private static final Map<String, String> CONSTRAINT_MESSAGES = Map.of(
            "uk_usuario_correo", "El correo ya está registrado.",
            "uk_usuario_ci", "La cédula ya está registrada.",
            "uk_doctor_correo", "El correo del doctor ya está registrado.",
            "uk_doctor_matricula", "La matrícula profesional ya está registrada.",
            "uk_especialidad_nombre", "Ya existe una especialidad con ese nombre.",
            "uk_cita_doctor_fecha_estado", "El doctor ya tiene una cita en ese horario."
    );
}
