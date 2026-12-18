package com.pragma.technology.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Tecnologías asociadas a una capacidad")
public class CapabilityTechnologiesDTO {

    @Schema(description = "Identificador de la capacidad", example = "1")
    private Long capabilityId;

    @Schema(description = "Tecnologías asociadas (id y nombre)")
    private List<TechnologySummaryDTO> technologies;
}
