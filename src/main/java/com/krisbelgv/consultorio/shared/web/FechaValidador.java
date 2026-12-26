package com.krisbelgv.consultorio.shared.web;

import com.krisbelgv.consultorio.shared.web.exception.FechaFueraDeRangoException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class FechaValidador {
    public void validarRangoFechas(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        LocalDate maxFuturo = hoy.plusMonths(1);

        validarFechaIndividual(fecha, hoy, maxFuturo, "La fecha");
        validarFechaIndividual(desde, hoy, maxFuturo, "La fecha 'desde'");
        validarFechaIndividual(hasta, hoy, maxFuturo, "La fecha 'hasta'");

        if(fecha != null && (desde != null || hasta != null)) {
            throw new FechaFueraDeRangoException("No puedes combinar 'fecha' con 'desde'/'hasta'.");
        }
        if(desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new FechaFueraDeRangoException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }
    }
    private void validarFechaIndividual(LocalDate fecha, LocalDate hoy, LocalDate maxFuturo, String nombreCampo) {
        if(fecha == null) return;
        if(fecha.isBefore(hoy) || fecha.isAfter(maxFuturo)) {
            throw new FechaFueraDeRangoException(nombreCampo + " debe estar entre hoy y dentro de un mes.");
        }
    }
}
