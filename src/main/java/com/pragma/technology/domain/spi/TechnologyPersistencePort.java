package com.pragma.technology.domain.spi;

import com.pragma.technology.domain.model.CapabilityTechnologies;
import com.pragma.technology.domain.model.Technology;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyPersistencePort {
    Mono<Technology> save(Technology technology);
    Mono<Boolean> existsByName(String name);
    Flux<Technology> findAll();
    Flux<Technology> findAllByIds(List<Long> ids);
    Mono<Void> saveCapabilityTechnologies(Long capabilityId, List<Long> technologyIds);
    Flux<Technology> findByCapabilityId(Long capabilityId);
    Flux<CapabilityTechnologies> findByCapabilityIds(List<Long> capabilityIds);
    Mono<Void> deleteByCapabilityIdAndOrphanTechnologies(Long capabilityId);
}
