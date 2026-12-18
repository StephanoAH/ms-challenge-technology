package com.pragma.technology.infrastructure.adapters.persistenceadapter.repository;

import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.CapabilityTechnologyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.Collection;

public interface CapabilityTechnologyRepository extends ReactiveCrudRepository<CapabilityTechnologyEntity, Long> {
    Flux<CapabilityTechnologyEntity> findByIdCapability(Long idCapability);
    Flux<CapabilityTechnologyEntity> findByIdCapabilityIn(Collection<Long> capabilityIds);
}
