package com.pragma.technology.infrastructure.adapters.persistenceadapter;

import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.exceptions.TechnicalException;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.CapabilityTechnologyRepository;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyPersistenceAdapterTest {

    @Mock
    private TechnologyRepository technologyRepository;

    @Mock
    private CapabilityTechnologyRepository capabilityTechnologyRepository;

    @Mock
    private TechnologyEntityMapper technologyEntityMapper;

    private TechnologyPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new TechnologyPersistenceAdapter(technologyRepository, capabilityTechnologyRepository, technologyEntityMapper);
    }

    @Test
    @DisplayName("Guarda la tecnología y retorna el modelo de dominio mapeado")
    void shouldSaveTechnology() {
        Technology domain = new Technology(null, "Java", "Backend language");
        TechnologyEntity entityToSave = new TechnologyEntity(null, "Java", "Backend language");
        TechnologyEntity savedEntity = new TechnologyEntity(1L, "Java", "Backend language");
        Technology savedDomain = new Technology(1L, "Java", "Backend language");

        when(technologyEntityMapper.toEntity(domain)).thenReturn(entityToSave);
        when(technologyRepository.save(entityToSave)).thenReturn(Mono.just(savedEntity));
        when(technologyEntityMapper.toModel(savedEntity)).thenReturn(savedDomain);

        StepVerifier.create(adapter.save(domain))
                .expectNext(savedDomain)
                .verifyComplete();
    }

    @Test
    @DisplayName("Mapea DataIntegrityViolationException a BusinessException(TECHNOLOGY_ALREADY_EXISTS)")
    void shouldMapDuplicateConstraintToBusinessException() {
        Technology domain = new Technology(null, "Java", "Backend language");
        TechnologyEntity entityToSave = new TechnologyEntity(null, "Java", "Backend language");

        when(technologyEntityMapper.toEntity(domain)).thenReturn(entityToSave);
        when(technologyRepository.save(entityToSave))
                .thenReturn(Mono.error(new DataIntegrityViolationException("Duplicate entry")));

        StepVerifier.create(adapter.save(domain))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_ALREADY_EXISTS);
                })
                .verify();
    }

    @Test
    @DisplayName("Mapea un error inesperado de persistencia a TechnicalException")
    void shouldMapUnexpectedErrorToTechnicalException() {
        Technology domain = new Technology(null, "Java", "Backend language");
        TechnologyEntity entityToSave = new TechnologyEntity(null, "Java", "Backend language");

        when(technologyEntityMapper.toEntity(domain)).thenReturn(entityToSave);
        when(technologyRepository.save(entityToSave))
                .thenReturn(Mono.error(new RuntimeException("Connection lost")));

        StepVerifier.create(adapter.save(domain))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(TechnicalException.class);
                    assertThat(((TechnicalException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS);
                })
                .verify();
    }

    @Test
    @DisplayName("Retorna true cuando la tecnología existe por nombre")
    void shouldReturnTrueWhenExistsByName() {
        when(technologyRepository.findByName("Java"))
                .thenReturn(Mono.just(new TechnologyEntity(1L, "Java", "Backend")));

        StepVerifier.create(adapter.existsByName("Java"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("Retorna false cuando la tecnología no existe por nombre")
    void shouldReturnFalseWhenNotExistsByName() {
        when(technologyRepository.findByName("Rust")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.existsByName("Rust"))
                .expectNext(false)
                .verifyComplete();
    }
}
