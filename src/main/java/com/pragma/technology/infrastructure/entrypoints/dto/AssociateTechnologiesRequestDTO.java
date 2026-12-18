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
@Schema(description = "Listado de identificadores de tecnologías a asociar a una capacidad")
public class AssociateTechnologiesRequestDTO {

    @Schema(description = "Identificadores únicos de tecnologías", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> technologyIds;
}
