package com.pragma.technology.infrastructure.entrypoints.handler;

import com.pragma.technology.domain.api.TechnologyServicePort;
import com.pragma.technology.domain.enums.TechnicalMessage;
import com.pragma.technology.domain.exceptions.BusinessException;
import com.pragma.technology.domain.exceptions.TechnicalException;
import com.pragma.technology.infrastructure.entrypoints.dto.AssociateTechnologiesRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.CapabilityTechnologiesDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyResponseDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologySummaryDTO;
import com.pragma.technology.infrastructure.entrypoints.mapper.TechnologyMapper;
import com.pragma.technology.infrastructure.entrypoints.util.APIResponse;
import com.pragma.technology.infrastructure.entrypoints.util.ErrorDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.pragma.technology.infrastructure.entrypoints.util.Constants.TECHNOLOGY_ERROR;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.X_MESSAGE_ID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TechnologyHandlerImpl {

    private final TechnologyServicePort technologyServicePort;
    private final TechnologyMapper technologyMapper;

    public Mono<ServerResponse> registerTechnology(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return request.bodyToMono(TechnologyRequestDTO.class)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                .flatMap(dto -> technologyServicePort.registerTechnology(technologyMapper.toDomain(dto), messageId)
                        .doOnSuccess(saved -> log.info("Technology created id={} name={} messageId={}",
                                saved.id(), saved.name(), messageId)))
                .map(technologyMapper::toResponseDTO)
                .flatMap(responseDTO -> buildSuccessResponse(HttpStatus.CREATED, messageId,
                        TechnicalMessage.TECHNOLOGY_CREATED, responseDTO))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getTechnologies(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parseIdListParam(request, "ids")
                .flatMapMany(technologyServicePort::getTechnologiesByIds)
                .map(technologyMapper::toSummaryDTO)
                .collectList()
                .flatMap(list -> buildSuccessResponse(HttpStatus.OK, messageId,
                        TechnicalMessage.TECHNOLOGIES_FOUND, list))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> associateTechnologiesToCapability(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "capabilityId", TechnicalMessage.INVALID_CAPABILITY_ID)
                .flatMap(capabilityId -> request.bodyToMono(AssociateTechnologiesRequestDTO.class)
                        .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                        .flatMap(body -> technologyServicePort.associateTechnologiesToCapability(
                                capabilityId, body.getTechnologyIds(), messageId)))
                .then(Mono.defer(() -> buildSuccessResponse(HttpStatus.CREATED, messageId,
                        TechnicalMessage.CAPABILITY_TECHNOLOGIES_ASSOCIATED, null)))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getTechnologiesByCapabilityId(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "capabilityId", TechnicalMessage.INVALID_CAPABILITY_ID)
                .flatMapMany(technologyServicePort::getTechnologiesByCapabilityId)
                .map(technologyMapper::toSummaryDTO)
                .collectList()
                .flatMap(list -> buildSuccessResponse(HttpStatus.OK, messageId,
                        TechnicalMessage.TECHNOLOGIES_FOUND, list))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getTechnologiesByCapabilityIds(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parseIdListParam(request, "capabilityIds")
                .flatMapMany(technologyServicePort::getTechnologiesByCapabilityIds)
                .map(technologyMapper::toCapabilityTechnologiesDTO)
                .collectList()
                .flatMap(list -> buildSuccessResponse(HttpStatus.OK, messageId,
                        TechnicalMessage.TECHNOLOGIES_FOUND, list))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> deleteTechnologiesByCapabilityId(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "capabilityId", TechnicalMessage.INVALID_CAPABILITY_ID)
                .flatMap(capId -> technologyServicePort.deleteTechnologiesByCapabilityId(capId, messageId))
                .then(Mono.defer(() -> buildSuccessResponse(HttpStatus.OK, messageId,
                        TechnicalMessage.CAPABILITY_TECHNOLOGIES_DELETED, null)))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    private Mono<Long> parsePathLong(ServerRequest request, String name, TechnicalMessage errorMessage) {
        try {
            return Mono.just(Long.parseLong(request.pathVariable(name)));
        } catch (NumberFormatException ex) {
            return Mono.error(new BusinessException(errorMessage));
        }
    }

    private Mono<List<Long>> parseIdListParam(ServerRequest request, String paramName) {
        List<String> rawValues = request.queryParams().get(paramName);
        if (rawValues == null || rawValues.isEmpty()) {
            return Mono.just(Collections.emptyList());
        }
        try {
            List<Long> ids = rawValues.stream()
                    .flatMap(value -> Arrays.stream(value.split(",")))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
            return Mono.just(ids);
        } catch (NumberFormatException ex) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS));
        }
    }

    private Mono<ServerResponse> handleErrors(Mono<ServerResponse> responseMono, String messageId) {
        return responseMono
                .doOnError(ex -> log.error("{} messageId={}", TECHNOLOGY_ERROR, messageId, ex))
                .onErrorResume(ServerWebInputException.class, ex -> buildErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        messageId,
                        TechnicalMessage.INVALID_REQUEST,
                        List.of(ErrorDTO.builder()
                                .code(TechnicalMessage.INVALID_REQUEST.getCode())
                                .message(TechnicalMessage.INVALID_REQUEST.getMessage())
                                .build())))
                .onErrorResume(BusinessException.class, ex -> {
                    HttpStatus status = resolveHttpStatus(ex.getTechnicalMessage());
                    return buildErrorResponse(
                            status,
                            messageId,
                            ex.getTechnicalMessage(),
                            List.of(ErrorDTO.builder()
                                    .code(ex.getTechnicalMessage().getCode())
                                    .param(ex.getTechnicalMessage().getParam())
                                    .message(ex.getTechnicalMessage().getMessage())
                                    .build()));
                })
                .onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        messageId,
                        TechnicalMessage.INTERNAL_ERROR,
                        List.of(ErrorDTO.builder()
                                .code(ex.getTechnicalMessage().getCode())
                                .param(ex.getTechnicalMessage().getParam())
                                .message(ex.getTechnicalMessage().getMessage())
                                .build())))
                .onErrorResume(ex -> buildErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        messageId,
                        TechnicalMessage.INTERNAL_ERROR,
                        List.of(ErrorDTO.builder()
                                .code(TechnicalMessage.INTERNAL_ERROR.getCode())
                                .message(TechnicalMessage.INTERNAL_ERROR.getMessage())
                                .build())));
    }

    private <T> Mono<ServerResponse> buildSuccessResponse(HttpStatus status, String identifier,
                                                          TechnicalMessage technicalMessage,
                                                          T data) {
        APIResponse<T> body = APIResponse.<T>builder()
                .code(technicalMessage.getCode())
                .message(technicalMessage.getMessage())
                .identifier(identifier)
                .date(Instant.now().toString())
                .data(data)
                .build();
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }

    private Mono<ServerResponse> buildErrorResponse(HttpStatus status, String identifier,
                                                    TechnicalMessage technicalMessage,
                                                    List<ErrorDTO> errors) {
        APIResponse<Void> body = APIResponse.<Void>builder()
                .code(technicalMessage.getCode())
                .message(technicalMessage.getMessage())
                .identifier(identifier)
                .date(Instant.now().toString())
                .errors(errors)
                .build();
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }

    private HttpStatus resolveHttpStatus(TechnicalMessage technicalMessage) {
        return switch (technicalMessage) {
            case TECHNOLOGY_ALREADY_EXISTS -> HttpStatus.CONFLICT;
            case TECHNOLOGY_NOT_FOUND -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    private String resolveMessageId(ServerRequest request) {
        String header = request.headers().firstHeader(X_MESSAGE_ID);
        return (header != null && !header.isBlank()) ? header : UUID.randomUUID().toString();
    }
}
