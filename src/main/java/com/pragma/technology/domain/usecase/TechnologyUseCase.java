package com.pragma.technology.domain.usecase;

import com.pragma.technology.domain.api.TechnologyServicePort;
import com.pragma.technology.domain.constants.Constants;
import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.model.CapabilityTechnologies;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.domain.model.TechnologySummary;
import com.pragma.technology.domain.spi.TechnologyPersistencePort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TechnologyUseCase implements TechnologyServicePort {

    private final TechnologyPersistencePort technologyPersistencePort;

    public TechnologyUseCase(TechnologyPersistencePort technologyPersistencePort) {
        this.technologyPersistencePort = technologyPersistencePort;
    }

    @Override
    public Mono<Technology> registerTechnology(Technology technology, String messageId) {
        return validateTechnology(technology)
                .flatMap(validTech -> technologyPersistencePort.existsByName(validTech.name())
                        .filter(exists -> !exists)
                        .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_ALREADY_EXISTS)))
                        .flatMap(notExists -> technologyPersistencePort.save(validTech)));
    }

    @Override
    public Flux<TechnologySummary> getTechnologiesByIds(List<Long> ids) {
        Flux<Technology> source = (ids == null || ids.isEmpty())
                ? technologyPersistencePort.findAll()
                : technologyPersistencePort.findAllByIds(ids);
        return source.map(tech -> new TechnologySummary(tech.id(), tech.name()));
    }

    @Override
    public Mono<Void> associateTechnologiesToCapability(Long capabilityId, List<Long> technologyIds, String messageId) {
        if (capabilityId == null || capabilityId <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_CAPABILITY_ID));
        }
        if (technologyIds == null || technologyIds.isEmpty()) {
            return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_IDS_REQUIRED));
        }
        Set<Long> uniqueIds = new HashSet<>(technologyIds);
        if (uniqueIds.size() != technologyIds.size() || uniqueIds.contains(null)) {
            return Mono.error(new BusinessException(TechnicalMessage.DUPLICATE_TECHNOLOGY_IDS));
        }

        return technologyPersistencePort.findAllByIds(technologyIds)
                .collectList()
                .flatMap(found -> {
                    if (found.size() != uniqueIds.size()) {
                        return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_NOT_FOUND));
                    }
                    return technologyPersistencePort.saveCapabilityTechnologies(capabilityId, technologyIds);
                });
    }

    @Override
    public Flux<TechnologySummary> getTechnologiesByCapabilityId(Long capabilityId) {
        if (capabilityId == null || capabilityId <= 0) {
            return Flux.error(new BusinessException(TechnicalMessage.INVALID_CAPABILITY_ID));
        }
        return technologyPersistencePort.findByCapabilityId(capabilityId)
                .map(tech -> new TechnologySummary(tech.id(), tech.name()));
    }

    @Override
    public Flux<CapabilityTechnologies> getTechnologiesByCapabilityIds(List<Long> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Flux.empty();
        }
        return technologyPersistencePort.findByCapabilityIds(capabilityIds);
    }

    @Override
    public Mono<Void> deleteTechnologiesByCapabilityId(Long capabilityId, String messageId) {
        if (capabilityId == null || capabilityId <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_CAPABILITY_ID));
        }
        return technologyPersistencePort.deleteByCapabilityIdAndOrphanTechnologies(capabilityId);
    }

    private Mono<Technology> validateTechnology(Technology technology) {
        if (technology == null) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST));
        }

        String name = technology.name() == null ? null : technology.name().trim();
        if (name == null || name.isEmpty()) {
            return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_NAME_REQUIRED));
        }
        if (name.length() > Constants.MAX_NAME_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_NAME_MAX_LENGTH));
        }

        String description = technology.description() == null ? null : technology.description().trim();
        if (description == null || description.isEmpty()) {
            return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_DESCRIPTION_REQUIRED));
        }
        if (description.length() > Constants.MAX_DESCRIPTION_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_DESCRIPTION_MAX_LENGTH));
        }

        return Mono.just(new Technology(null, name, description));
    }
}
