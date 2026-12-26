package com.krisbelgv.consultorio.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
            info = @Info(
            title = "API de Consultorio",
            version = "1.0",
            description = "Documentación de los endpoints para la gestión de doctores, usuarios y citas del consultorio"
        )
)
public class OpenApiConfig {}
