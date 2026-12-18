package com.pragma.technology;

import com.pragma.technology.domain.api.TechnologyServicePort;
import com.pragma.technology.domain.spi.TechnologyPersistencePort;
import com.pragma.technology.domain.usecase.TechnologyUseCase;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.TechnologyPersistenceAdapter;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.CapabilityTechnologyEntity;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.CapabilityTechnologyRepository;
import com.pragma.technology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import com.pragma.technology.infrastructure.entrypoints.RouterRest;
import com.pragma.technology.infrastructure.entrypoints.dto.AssociateTechnologiesRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.handler.TechnologyHandlerImpl;
import com.pragma.technology.infrastructure.entrypoints.mapper.TechnologyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.pragma.technology.infrastructure.entrypoints.util.Constants.CAPABILITY_TECHNOLOGIES_BATCH_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.TECHNOLOGIES_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.X_MESSAGE_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Full-chain reactive verification of ms-challenge-technology using real RouterRest, Handler,
 * real MapStruct mappers, real TechnologyUseCase, and real PersistenceAdapter.
 */
@ExtendWith(MockitoExtension.class)
class TechnologyEndToEndTest {

    @Mock
    private TechnologyRepository technologyRepository;

    @Mock
    private CapabilityTechnologyRepository capabilityTechnologyRepository;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        TechnologyEntityMapper entityMapper = Mappers.getMapper(TechnologyEntityMapper.class);
        TechnologyMapper entryMapper = Mappers.getMapper(TechnologyMapper.class);

        TechnologyPersistencePort persistencePort = new TechnologyPersistenceAdapter(
                technologyRepository, capabilityTechnologyRepository, entityMapper);
        TechnologyServicePort servicePort = new TechnologyUseCase(persistencePort);
        TechnologyHandlerImpl handler = new TechnologyHandlerImpl(servicePort, entryMapper);
        RouterFunction<ServerResponse> router = new RouterRest().routerFunction(handler);

        webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    @DisplayName("HU 1 - Happy path: crea tecnología, recorta espacios y devuelve mensaje en español (201)")
    void shouldCreateTechnologyEndToEndWithSpanishMessage() {
        when(technologyRepository.findByName("Java")).thenReturn(Mono.empty());
        when(technologyRepository.save(any(TechnologyEntity.class)))
                .thenAnswer(inv -> {
                    TechnologyEntity entity = inv.getArgument(0);
                    return Mono.just(new TechnologyEntity(10L, entity.getName(), entity.getDescription()));
                });

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .header(X_MESSAGE_ID, "e2e-001")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("  Java  ", "  Lenguaje orientado a objetos para backend  "))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.message").isEqualTo("Tecnología creada exitosamente")
                .jsonPath("$.identifier").isEqualTo("e2e-001")
                .jsonPath("$.data.id").isEqualTo(10)
                .jsonPath("$.data.name").isEqualTo("Java")
                .jsonPath("$.data.description").isEqualTo("Lenguaje orientado a objetos para backend");
    }

    @Test
    @DisplayName("HU 1 - Nombre repetido devuelve 409 Conflict con mensaje en español")
    void shouldRejectDuplicateNameWithSpanishMessage() {
        when(technologyRepository.findByName("Java"))
                .thenReturn(Mono.just(new TechnologyEntity(1L, "Java", "Existente")));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("Java", "Otra descripción"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("409")
                .jsonPath("$.message").isEqualTo("El nombre de la tecnología ya se encuentra registrado")
                .jsonPath("$.errors[0].param").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("El nombre de la tecnología ya se encuentra registrado");
    }

    @Test
    @DisplayName("HU 1 - Condición de carrera en BD (UNIQUE constraint) devuelve 409 Conflict en español")
    void shouldHandleDatabaseUniqueRaceConditionInSpanish() {
        when(technologyRepository.findByName("Kotlin")).thenReturn(Mono.empty());
        when(technologyRepository.save(any(TechnologyEntity.class)))
                .thenReturn(Mono.error(new DataIntegrityViolationException("Duplicate key")));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("Kotlin", "Lenguaje moderno para la JVM"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.message").isEqualTo("El nombre de la tecnología ya se encuentra registrado");
    }

    @Test
    @DisplayName("HU 1 - Nombre obligatorio devuelve 400 Bad Request en español")
    void shouldRejectBlankNameInSpanish() {
        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("   ", "Descripción válida"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("El nombre de la tecnología es obligatorio")
                .jsonPath("$.errors[0].param").isEqualTo("name");
    }

    @Test
    @DisplayName("HU 1 - Nombre > 50 caracteres devuelve 400 Bad Request en español")
    void shouldRejectNameOver50CharsInSpanish() {
        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("x".repeat(51), "Descripción válida"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("El nombre de la tecnología no puede superar los 50 caracteres")
                .jsonPath("$.errors[0].param").isEqualTo("name");
    }

    @Test
    @DisplayName("HU 1 - Descripción obligatoria devuelve 400 Bad Request en español")
    void shouldRejectMissingDescriptionInSpanish() {
        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("Angular", ""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("La descripción de la tecnología es obligatoria")
                .jsonPath("$.errors[0].param").isEqualTo("description");
    }

    @Test
    @DisplayName("HU 1 - Descripción > 90 caracteres devuelve 400 Bad Request en español")
    void shouldRejectDescriptionOver90CharsInSpanish() {
        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("Angular", "d".repeat(91)))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("La descripción de la tecnología no puede superar los 90 caracteres")
                .jsonPath("$.errors[0].param").isEqualTo("description");
    }

    @Test
    @DisplayName("HU 1 - JSON malformado devuelve 400 Bad Request en español")
    void shouldRejectMalformedJsonInSpanish() {
        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{invalid-json")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("Solicitud inválida, por favor verifique los datos enviados");
    }

    @Test
    @DisplayName("HU 1 - Error inesperado de BD devuelve 500 Internal Server Error en español")
    void shouldHandleDatabaseErrorInSpanish() {
        when(technologyRepository.findByName("Go"))
                .thenReturn(Mono.error(new RuntimeException("DB timeout")));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new TechnologyRequestDTO("Go", "Lenguaje concurrente de Google"))
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.code").isEqualTo("500")
                .jsonPath("$.message").isEqualTo("Ocurrió un error interno, por favor intente nuevamente");
    }

    @Test
    @DisplayName("Soporte HU 2 - Asocia tecnologías a una capacidad y devuelve 201 en español")
    void shouldAssociateTechnologiesToCapability() {
        when(technologyRepository.findByIdIn(List.of(1L, 2L, 3L)))
                .thenReturn(Flux.just(
                        new TechnologyEntity(1L, "Java", "Backend"),
                        new TechnologyEntity(2L, "Spring", "Framework"),
                        new TechnologyEntity(3L, "MySQL", "Database")
                ));
        when(capabilityTechnologyRepository.saveAll(anyIterable()))
                .thenReturn(Flux.just(
                        new CapabilityTechnologyEntity(1L, 1L, 10L),
                        new CapabilityTechnologyEntity(2L, 2L, 10L),
                        new CapabilityTechnologyEntity(3L, 3L, 10L)
                ));

        webTestClient.post()
                .uri("/api/v1/technologies/capabilities/10")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AssociateTechnologiesRequestDTO(List.of(1L, 2L, 3L)))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.message").isEqualTo("Tecnologías asociadas exitosamente a la capacidad");
    }

    @Test
    @DisplayName("Soporte HU 3 - Consulta tecnologías por lote de capacidades")
    void shouldGetTechnologiesByCapabilityIdsBatch() {
        when(capabilityTechnologyRepository.findByIdCapabilityIn(List.of(10L, 20L)))
                .thenReturn(Flux.just(
                        new CapabilityTechnologyEntity(1L, 1L, 10L),
                        new CapabilityTechnologyEntity(2L, 2L, 10L),
                        new CapabilityTechnologyEntity(3L, 3L, 20L)
                ));
        when(technologyRepository.findByIdIn(any()))
                .thenReturn(Flux.just(
                        new TechnologyEntity(1L, "Java", "Backend"),
                        new TechnologyEntity(2L, "Spring", "Framework"),
                        new TechnologyEntity(3L, "Angular", "Frontend")
                ));

        webTestClient.get()
                .uri(CAPABILITY_TECHNOLOGIES_BATCH_PATH + "?capabilityIds=10,20")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("200")
                .jsonPath("$.data[0].capabilityId").isEqualTo(10)
                .jsonPath("$.data[0].technologies.length()").isEqualTo(2)
                .jsonPath("$.data[1].capabilityId").isEqualTo(20)
                .jsonPath("$.data[1].technologies[0].name").isEqualTo("Angular");
    }

    @Test
    @DisplayName("Soporte HU 6 - Elimina tecnología huérfana y conserva tecnología referenciada por otra capacidad")
    void shouldDeleteOnlyOrphanTechnologiesOnCapabilityRemoval() {
        when(capabilityTechnologyRepository.findByIdCapability(10L))
                .thenReturn(Flux.just(
                        new CapabilityTechnologyEntity(1L, 1L, 10L),
                        new CapabilityTechnologyEntity(2L, 2L, 10L)
                ));
        when(capabilityTechnologyRepository.deleteByIdCapability(10L)).thenReturn(Mono.empty());
        when(capabilityTechnologyRepository.countByIdTechnology(1L)).thenReturn(Mono.just(0L));
        when(capabilityTechnologyRepository.countByIdTechnology(2L)).thenReturn(Mono.just(1L));
        when(technologyRepository.deleteById(1L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/v1/technologies/capabilities/10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("200")
                .jsonPath("$.message").isEqualTo("Asociaciones y tecnologías sin referencias eliminadas exitosamente");

        verify(technologyRepository).deleteById(1L);
        verify(technologyRepository, never()).deleteById(2L);
    }
}
