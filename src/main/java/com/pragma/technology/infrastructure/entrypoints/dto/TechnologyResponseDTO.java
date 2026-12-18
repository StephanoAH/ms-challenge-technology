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
@Schema(description = "Información de la tecnología registrada")
public class TechnologyResponseDTO {

    @Schema(description = "Identificador único de la tecnología", example = "1")
    private Long id;

    @Schema(description = "Nombre de la tecnología", example = "Java")
    private String name;

    @Schema(description = "Descripción de la tecnología", example = "Lenguaje de programación orientado a objetos para desarrollo backend")
    private String description;
}
