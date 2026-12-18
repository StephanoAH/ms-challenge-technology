package com.pragma.technology.infrastructure.adapters.persistenceadapter;

import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.exceptions.TechnicalException;
import com.pragma.technology.domain.model.CapabilityTechnologies;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.domain.model.TechnologySummary;
import com.pragma.technology.domain.spi.TechnologyPersistencePort;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.CapabilityTechnologyEntity;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.CapabilityTechnologyRepository;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
public class TechnologyPersistenceAdapter implements TechnologyPersistencePort {

    private final TechnologyRepository technologyRepository;
    private final CapabilityTechnologyRepository capabilityTechnologyRepository;
    private final TechnologyEntityMapper technologyEntityMapper;

    @Override
    public Mono<Technology> save(Technology technology) {
        return technologyRepository.save(technologyEntityMapper.toEntity(technology))
                .map(technologyEntityMapper::toModel)
                .onErrorMap(DataIntegrityViolationException.class, ex -> {
                    log.warn("Duplicate technology constraint violation for name={}", technology.name());
                    return new BusinessException(TechnicalMessage.TECHNOLOGY_ALREADY_EXISTS);
                })
                .onErrorMap(ex -> !(ex instanceof BusinessException), ex -> {
                    log.error("Unexpected database error while saving technology", ex);
                    return new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS);
                });
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return technologyRepository.findByName(name)
                .map(entity -> true)
                .defaultIfEmpty(false)
                .onErrorMap(ex -> {
                    log.error("Unexpected database error while checking technology existence by name={}", name, ex);
                    return new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS);
                });
    }

    @Override
    public Flux<Technology> findAll() {
        return technologyRepository.findAll()
                .map(technologyEntityMapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<Technology> findAllByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }
        return technologyRepository.findByIdIn(ids)
                .map(technologyEntityMapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Void> saveCapabilityTechnologies(Long capabilityId, List<Long> technologyIds) {
        List<CapabilityTechnologyEntity> entities = technologyIds.stream()
                .map(techId -> new CapabilityTechnologyEntity(null, techId, capabilityId))
                .toList();
        return capabilityTechnologyRepository.saveAll(entities)
                .then()
                .onErrorMap(DataIntegrityViolationException.class, ex -> {
                    log.warn("Constraint violation associating technologies to capabilityId={}", capabilityId);
                    return new BusinessException(TechnicalMessage.DUPLICATE_TECHNOLOGY_IDS);
                })
                .onErrorMap(ex -> !(ex instanceof BusinessException), ex -> {
                    log.error("Unexpected database error associating technologies to capabilityId={}", capabilityId, ex);
                    return new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS);
                });
    }

    @Override
    public Flux<Technology> findByCapabilityId(Long capabilityId) {
        return capabilityTechnologyRepository.findByIdCapability(capabilityId)
                .map(CapabilityTechnologyEntity::getIdTechnology)
                .collectList()
                .flatMapMany(techIds -> techIds.isEmpty() ? Flux.empty() : technologyRepository.findByIdIn(techIds))
                .map(technologyEntityMapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<CapabilityTechnologies> findByCapabilityIds(List<Long> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Flux.empty();
        }
        return capabilityTechnologyRepository.findByIdCapabilityIn(capabilityIds)
                .collectList()
                .flatMapMany(links -> {
                    if (links.isEmpty()) {
                        return Flux.fromIterable(capabilityIds)
                                .map(capId -> new CapabilityTechnologies(capId, Collections.emptyList()));
                    }
                    Set<Long> techIds = links.stream()
                            .map(CapabilityTechnologyEntity::getIdTechnology)
                            .collect(Collectors.toSet());
                    return technologyRepository.findByIdIn(techIds)
                            .collectMap(entity -> entity.getId(),
                                    entity -> new TechnologySummary(entity.getId(), entity.getName()))
                            .flatMapMany(techMap -> {
                                Map<Long, List<TechnologySummary>> grouped = links.stream()
                                        .collect(Collectors.groupingBy(
                                                CapabilityTechnologyEntity::getIdCapability,
                                                Collectors.mapping(
                                                        link -> techMap.get(link.getIdTechnology()),
                                                        Collectors.filtering(Objects::nonNull, Collectors.toList())
                                                )
                                        ));
                                return Flux.fromIterable(capabilityIds)
                                        .map(capId -> new CapabilityTechnologies(
                                                capId,
                                                grouped.getOrDefault(capId, Collections.emptyList())
                                        ));
                            });
                })
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    @Transactional
    public Mono<Void> deleteByCapabilityIdAndOrphanTechnologies(Long capabilityId) {
        return capabilityTechnologyRepository.findByIdCapability(capabilityId)
                .map(CapabilityTechnologyEntity::getIdTechnology)
                .distinct()
                .collectList()
                .flatMap(linkedTechIds -> capabilityTechnologyRepository.deleteByIdCapability(capabilityId)
                        .thenMany(Flux.fromIterable(linkedTechIds))
                        .concatMap(techId -> capabilityTechnologyRepository.countByIdTechnology(techId)
                                .filter(count -> count == 0)
                                .flatMap(zero -> technologyRepository.deleteById(techId)))
                        .then())
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }
}
