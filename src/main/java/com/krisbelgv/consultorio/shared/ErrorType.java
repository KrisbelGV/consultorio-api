package com.krisbelgv.consultorio.shared;

public final class ErrorType {

    public static final String BASE_TYPE = "https://consultorio.krisbelgv.dev/errores/";

    public static final String DATOS_INVALIDOS = "datos-invalidos";
    public static final String ERROR_INTERNO = "error-interno";
    public static final String CONFLICTO_DATOS_EXISTENTES = "conflicto-datos-existentes";
    public static final String NO_AUTENTICADO = "no-autenticado";
    public static final String ACCESO_DENEGADO = "acceso-denegado";

    public static final String CONFLICTO_HORARIO = "conflicto-horario";
    public static final String DIA_NO_PERMITIDO = "dia-no-permitido";
    public static final String DOCTOR_NO_ENCONTRADO = "doctor-no-encontrado";
    public static final String DURACION_HORARIO_INVALIDA = "duracion-horario-invalida";
    public static final String ESPECIALIDAD_NO_ENCONTRADA = "especialidad-no-encontrada";
    public static final String HORARIO_FUERA_DE_RANGO = "horario-fuera-de-rango";
    public static final String HORARIO_NO_ENCONTRADO = "horario-no-encontrado";

    public static final String USUARIO_NO_ENCONTRADO = "usuario-no-encontrado";
    public static final String CREDENCIALES_INVALIDAS = "credenciales-invalidas";

    public static final String CITA_NO_ENCONTRADA = "cita-no-encontrada";
    public static final String DOCTOR_NO_DISPONIBLE = "doctor-no-disponible";
    public static final String DOCTOR_FUERA_DE_HORARIO = "doctor-fuera-de-horario";
    public static final String ESPECIALIDAD_NO_COINCIDE = "especialidad-no-coincide";
    public static final String HORARIO_NO_DISPONIBLE = "horario-no-disponible";
    public static final String CITA_NO_PERTENECE_AL_USUARIO = "cita-no-pertenece-al-usuario";
    public static final String CITA_YA_CANCELADA = "cita-ya-cancelada";
    public static final String FECHA_FUERA_DE_RANGO = "fecha-fuera-de-rango";

    private ErrorType(){}
}
