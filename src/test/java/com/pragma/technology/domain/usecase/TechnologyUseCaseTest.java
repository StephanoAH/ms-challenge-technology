package com.pragma.technology.domain.usecase;

import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.domain.spi.TechnologyPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyUseCaseTest {

    @Mock
    private TechnologyPersistencePort technologyPersistencePort;

    private TechnologyUseCase technologyUseCase;

    @BeforeEach
    void setUp() {
        technologyUseCase = new TechnologyUseCase(technologyPersistencePort);
    }

    @Test
    @DisplayName("Should register technology successfully when data is valid and unique")
    void shouldRegisterTechnologySuccessfully() {
        Technology input = new Technology(null, "  Java  ", "  Lenguaje orientado a objetos  ");
        Technology expected = new Technology(1L, "Java", "Lenguaje orientado a objetos");

        when(technologyPersistencePort.existsByName("Java")).thenReturn(Mono.just(false));
        when(technologyPersistencePort.save(new Technology(null, "Java", "Lenguaje orientado a objetos")))
                .thenReturn(Mono.just(expected));

        StepVerifier.create(technologyUseCase.registerTechnology(input, "msg-1"))
                .expectNext(expected)
                .verifyComplete();

        verify(technologyPersistencePort).existsByName("Java");
        verify(technologyPersistencePort).save(new Technology(null, "Java", "Lenguaje orientado a objetos"));
    }

    @Test
    @DisplayName("Should succeed at exact max lengths (name=50, description=90)")
    void shouldRegisterTechnologyAtBoundaryLengths() {
        String name50 = "a".repeat(50);
        String desc90 = "b".repeat(90);
        Technology input = new Technology(null, name50, desc90);
        Technology saved = new Technology(2L, name50, desc90);

        when(technologyPersistencePort.existsByName(name50)).thenReturn(Mono.just(false));
        when(technologyPersistencePort.save(input)).thenReturn(Mono.just(saved));

        StepVerifier.create(technologyUseCase.registerTechnology(input, "msg-2"))
                .expectNext(saved)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail with TECHNOLOGY_ALREADY_EXISTS when technology name is duplicated")
    void shouldFailWhenTechnologyAlreadyExists() {
        Technology input = new Technology(null, "Java", "Backend language");

        when(technologyPersistencePort.existsByName("Java")).thenReturn(Mono.just(true));

        StepVerifier.create(technologyUseCase.registerTechnology(input, "msg-3"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_ALREADY_EXISTS);
                })
                .verify();

        verify(technologyPersistencePort, never()).save(any());
    }

    @Test
    @DisplayName("Should fail when technology payload is null")
    void shouldFailWhenTechnologyIsNull() {
        StepVerifier.create(technologyUseCase.registerTechnology(null, "msg-4"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.INVALID_REQUEST);
                })
                .verify();
    }

    @Test
    @DisplayName("Should fail when name is null or blank")
    void shouldFailWhenNameIsMissing() {
        Technology blankName = new Technology(null, "   ", "Valid description");

        StepVerifier.create(technologyUseCase.registerTechnology(blankName, "msg-5"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_NAME_REQUIRED);
                })
                .verify();

        verify(technologyPersistencePort, never()).existsByName(any());
    }

    @Test
    @DisplayName("Should fail when name exceeds 50 characters")
    void shouldFailWhenNameExceedsMaxLength() {
        Technology longName = new Technology(null, "a".repeat(51), "Valid description");

        StepVerifier.create(technologyUseCase.registerTechnology(longName, "msg-6"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_NAME_MAX_LENGTH);
                })
                .verify();

        verify(technologyPersistencePort, never()).existsByName(any());
    }

    @Test
    @DisplayName("Should fail when description is null or blank")
    void shouldFailWhenDescriptionIsMissing() {
        Technology blankDescription = new Technology(null, "Java", "   ");

        StepVerifier.create(technologyUseCase.registerTechnology(blankDescription, "msg-7"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_DESCRIPTION_REQUIRED);
                })
                .verify();

        verify(technologyPersistencePort, never()).existsByName(any());
    }

    @Test
    @DisplayName("Should fail when description exceeds 90 characters")
    void shouldFailWhenDescriptionExceedsMaxLength() {
        Technology longDescription = new Technology(null, "Java", "b".repeat(91));

        StepVerifier.create(technologyUseCase.registerTechnology(longDescription, "msg-8"))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECHNOLOGY_DESCRIPTION_MAX_LENGTH);
                })
                .verify();

        verify(technologyPersistencePort, never()).existsByName(any());
    }
}
