package com.pragma.technology.infrastructure.entrypoints.mapper;

import com.pragma.technology.domain.model.CapabilityTechnologies;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.domain.model.TechnologySummary;
import com.pragma.technology.infrastructure.entrypoints.dto.CapabilityTechnologiesDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyResponseDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologySummaryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TechnologyMapper {

    @Mapping(target = "id", ignore = true)
    Technology toDomain(TechnologyRequestDTO requestDTO);

    TechnologyResponseDTO toResponseDTO(Technology technology);

    TechnologySummaryDTO toSummaryDTO(TechnologySummary summary);

    CapabilityTechnologiesDTO toCapabilityTechnologiesDTO(CapabilityTechnologies capabilityTechnologies);
}
