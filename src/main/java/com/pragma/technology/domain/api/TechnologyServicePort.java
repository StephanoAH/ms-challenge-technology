package com.pragma.technology.domain.api;

import com.pragma.technology.domain.model.CapabilityTechnologies;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.domain.model.TechnologySummary;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyServicePort {
    Mono<Technology> registerTechnology(Technology technology, String messageId);
    Flux<TechnologySummary> getTechnologiesByIds(List<Long> ids);
    Mono<Void> associateTechnologiesToCapability(Long capabilityId, List<Long> technologyIds, String messageId);
    Flux<TechnologySummary> getTechnologiesByCapabilityId(Long capabilityId);
    Flux<CapabilityTechnologies> getTechnologiesByCapabilityIds(List<Long> capabilityIds);
    Mono<Void> deleteTechnologiesByCapabilityId(Long capabilityId, String messageId);
}
