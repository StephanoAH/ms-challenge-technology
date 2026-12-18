package com.pragma.technology.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos requeridos para registrar una nueva tecnología")
public class TechnologyRequestDTO {

    @Schema(description = "Nombre único de la tecnología (máximo 50 caracteres)", example = "Java", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Descripción de la tecnología (máximo 90 caracteres)", example = "Lenguaje de programación orientado a objetos para desarrollo backend", maxLength = 90, requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;
}
