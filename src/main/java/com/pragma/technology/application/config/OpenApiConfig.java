package com.pragma.technology.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI technologyOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("— Microservicio de Tecnologías")
                        .description("Microservicio reactivo para la gestión de tecnologías")
                        .version("1.0.0"));
    }
}
