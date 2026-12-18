package com.pragma.technology.infrastructure.entrypoints.handler;

import com.pragma.technology.domain.api.TechnologyServicePort;
import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.exceptions.TechnicalException;
import com.pragma.technology.domain.model.Technology;
import com.pragma.technology.infrastructure.entrypoints.RouterRest;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyResponseDTO;
import com.pragma.technology.infrastructure.entrypoints.mapper.TechnologyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static com.pragma.technology.infrastructure.entrypoints.util.Constants.TECHNOLOGIES_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.X_MESSAGE_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyHandlerImplTest {

    @Mock
    private TechnologyServicePort technologyServicePort;

    @Mock
    private TechnologyMapper technologyMapper;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        TechnologyHandlerImpl handler = new TechnologyHandlerImpl(technologyServicePort, technologyMapper);
        RouterFunction<ServerResponse> router = new RouterRest().routerFunction(handler);
        webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    @DisplayName("POST /api/v1/technologies retorna 201 Created cuando el payload es válido")
    void shouldReturn201WhenTechnologyCreated() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "Lenguaje backend");
        Technology domain = new Technology(null, "Java", "Lenguaje backend");
        Technology saved = new Technology(1L, "Java", "Lenguaje backend");
        TechnologyResponseDTO responseDTO = new TechnologyResponseDTO(1L, "Java", "Lenguaje backend");

        when(technologyMapper.toDomain(request)).thenReturn(domain);
        when(technologyServicePort.registerTechnology(eq(domain), eq("trace-123"))).thenReturn(Mono.just(saved));
        when(technologyMapper.toResponseDTO(saved)).thenReturn(responseDTO);

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .header(X_MESSAGE_ID, "trace-123")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.message").isEqualTo("Tecnología creada exitosamente")
                .jsonPath("$.identifier").isEqualTo("trace-123")
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.name").isEqualTo("Java")
                .jsonPath("$.data.description").isEqualTo("Lenguaje backend");
    }

    @Test
    @DisplayName("POST /api/v1/technologies retorna 409 Conflict cuando el nombre de la tecnología ya existe")
    void shouldReturn409WhenTechnologyAlreadyExists() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "Lenguaje backend");
        Technology domain = new Technology(null, "Java", "Lenguaje backend");

        when(technologyMapper.toDomain(request)).thenReturn(domain);
        when(technologyServicePort.registerTechnology(eq(domain), any()))
                .thenReturn(Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_ALREADY_EXISTS)));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("409")
                .jsonPath("$.message").isEqualTo("El nombre de la tecnología ya se encuentra registrado")
                .jsonPath("$.errors[0].param").isEqualTo("name");
    }

    @Test
    @DisplayName("POST /api/v1/technologies retorna 400 Bad Request ante un error de validación")
    void shouldReturn400OnValidationError() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "");
        Technology domain = new Technology(null, "Java", "");

        when(technologyMapper.toDomain(request)).thenReturn(domain);
        when(technologyServicePort.registerTechnology(eq(domain), any()))
                .thenReturn(Mono.error(new BusinessException(TechnicalMessage.TECHNOLOGY_DESCRIPTION_REQUIRED)));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("La descripción de la tecnología es obligatoria")
                .jsonPath("$.errors[0].param").isEqualTo("description");
    }

    @Test
    @DisplayName("POST /api/v1/technologies retorna 500 Internal Server Error ante TechnicalException")
    void shouldReturn500OnTechnicalException() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "Lenguaje backend");
        Technology domain = new Technology(null, "Java", "Lenguaje backend");

        when(technologyMapper.toDomain(request)).thenReturn(domain);
        when(technologyServicePort.registerTechnology(eq(domain), any()))
                .thenReturn(Mono.error(new TechnicalException(TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS)));

        webTestClient.post()
                .uri(TECHNOLOGIES_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.code").isEqualTo("500")
                .jsonPath("$.message").isEqualTo("Ocurrió un error interno, por favor intente nuevamente");
    }
}
