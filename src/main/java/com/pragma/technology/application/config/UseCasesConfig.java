package com.pragma.technology.application.config;

import com.pragma.technology.domain.api.TechnologyServicePort;
import com.pragma.technology.domain.spi.TechnologyPersistencePort;
import com.pragma.technology.domain.usecase.TechnologyUseCase;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.TechnologyPersistenceAdapter;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.CapabilityTechnologyRepository;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class UseCasesConfig {

    private final TechnologyRepository technologyRepository;
    private final CapabilityTechnologyRepository capabilityTechnologyRepository;
    private final TechnologyEntityMapper technologyEntityMapper;

    @Bean
    public TechnologyPersistencePort technologyPersistencePort() {
        return new TechnologyPersistenceAdapter(technologyRepository, capabilityTechnologyRepository, technologyEntityMapper);
    }

    @Bean
    public TechnologyServicePort technologyServicePort(TechnologyPersistencePort technologyPersistencePort) {
        return new TechnologyUseCase(technologyPersistencePort);
    }
}
