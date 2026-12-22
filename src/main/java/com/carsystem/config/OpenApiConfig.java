package com.carsystem.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "CarSystem API",
        description = "Sistema Integrado de Atendimento e Execução de Serviços para oficinas mecânicas",
        version = "0.0.1"))
public class OpenApiConfig {
}
