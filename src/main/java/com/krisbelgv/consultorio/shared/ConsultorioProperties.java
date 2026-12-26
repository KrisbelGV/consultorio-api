package com.krisbelgv.consultorio.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "consultorio")
public class ConsultorioProperties {

    private Duration duracionMinima;

    private LocalTime apertura;
    private LocalTime cierre;
    private List<DiaSemana> diasPermitidos;

    public Duration getDuracionMinima() {
        return duracionMinima;
    }

    public void setDuracionMinima(Duration duracionMinima) {
        this.duracionMinima = duracionMinima;
    }

    public LocalTime getApertura() {
        return apertura;
    }

    public void setApertura(LocalTime apertura) {
        this.apertura = apertura;
    }

    public LocalTime getCierre() {
        return cierre;
    }

    public void setCierre(LocalTime cierre) {
        this.cierre = cierre;
    }

    public List<DiaSemana> getDiasPermitidos() {
        return diasPermitidos;
    }

    public void setDiasPermitidos(List<DiaSemana> diasPermitidos) {
        this.diasPermitidos = diasPermitidos;
    }
}
