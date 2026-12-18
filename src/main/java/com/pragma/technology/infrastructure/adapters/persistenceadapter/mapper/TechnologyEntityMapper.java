package com.pragma.technology.infrastructure.adapters.persistenceadapter.mapper;

import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TechnologyEntityMapper {
    Technology toModel(TechnologyEntity entity);
    TechnologyEntity toEntity(Technology technology);
}
