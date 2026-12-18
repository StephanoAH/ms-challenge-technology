package com.pragma.technology.infrastructure.entrypoints;

import com.pragma.technology.infrastructure.entrypoints.dto.AssociateTechnologiesRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.dto.TechnologyRequestDTO;
import com.pragma.technology.infrastructure.entrypoints.handler.TechnologyHandlerImpl;
import com.pragma.technology.infrastructure.entrypoints.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static com.pragma.technology.infrastructure.entrypoints.util.Constants.CAPABILITY_TECHNOLOGIES_BATCH_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.CAPABILITY_TECHNOLOGIES_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.TECHNOLOGIES_PATH;
import static com.pragma.technology.infrastructure.entrypoints.util.Constants.X_MESSAGE_ID;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = TECHNOLOGIES_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "registerTechnology",
                    operation = @Operation(
                            operationId = "registerTechnology",
                            summary = "Registrar una nueva tecnología (HU 1)",
                            description = "Registra una tecnología validando nombre único (máx. 50 caracteres) y descripción obligatoria (máx. 90 caracteres).",
                            tags = {"Tecnologías"},
                            parameters = {
                                    @Parameter(in = ParameterIn.HEADER, name = X_MESSAGE_ID, description = "Identificador opcional de trazabilidad")
                            },
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            schema = @Schema(implementation = TechnologyRequestDTO.class),
                                            examples = @ExampleObject(
                                                    name = "Registrar tecnología (solo ADMIN)",
                                                    value = "{\"name\":\"Java\",\"description\":\"Lenguaje de programación orientado a objetos para desarrollo backend\"}"
                                            )
                                    )
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Tecnología creada exitosamente",
                                            content = @Content(schema = @Schema(implementation = APIResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Error de validación en los datos enviados",
                                            content = @Content(schema = @Schema(implementation = APIResponse.class))),
                                    @ApiResponse(responseCode = "409", description = "El nombre de la tecnología ya se encuentra registrado",
                                            content = @Content(schema = @Schema(implementation = APIResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                                            content = @Content(schema = @Schema(implementation = APIResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = TECHNOLOGIES_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "getTechnologies",
                    operation = @Operation(
                            operationId = "getTechnologies",
                            summary = "Consultar tecnologías por IDs",
                            description = "Retorna el listado de tecnologías (id y nombre), filtrando opcionalmente por el parámetro `ids`.",
                            tags = {"Tecnologías"},
                            parameters = {
                                    @Parameter(in = ParameterIn.HEADER, name = X_MESSAGE_ID, description = "Identificador opcional de trazabilidad"),
                                    @Parameter(in = ParameterIn.QUERY, name = "ids", description = "IDs de tecnologías separados por coma")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Tecnologías consultadas exitosamente")
                            }
                    )
            ),
            @RouterOperation(
                    path = CAPABILITY_TECHNOLOGIES_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "associateTechnologiesToCapability",
                    operation = @Operation(
                            operationId = "associateTechnologiesToCapability",
                            summary = "Asociar tecnologías a una capacidad (soporte HU 2)",
                            tags = {"Tecnologías por Capacidad"},
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "capabilityId", required = true, description = "ID de la capacidad")
                            },
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            schema = @Schema(implementation = AssociateTechnologiesRequestDTO.class),
                                            examples = @ExampleObject(
                                                    name = "Asociar tecnologías a capacidad (solo ADMIN)",
                                                    value = "{\"technologyIds\":[1,2,3]}"
                                            )
                                    )
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Tecnologías asociadas exitosamente a la capacidad"),
                                    @ApiResponse(responseCode = "400", description = "Datos inválidos o tecnologías duplicadas"),
                                    @ApiResponse(responseCode = "404", description = "Una o más tecnologías no existen")
                            }
                    )
            ),
            @RouterOperation(
                    path = CAPABILITY_TECHNOLOGIES_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "getTechnologiesByCapabilityId",
                    operation = @Operation(
                            operationId = "getTechnologiesByCapabilityId",
                            summary = "Consultar tecnologías asociadas a una capacidad (soporte HU 3)",
                            tags = {"Tecnologías por Capacidad"},
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "capabilityId", required = true, description = "ID de la capacidad")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Tecnologías consultadas exitosamente")
                            }
                    )
            ),
            @RouterOperation(
                    path = CAPABILITY_TECHNOLOGIES_BATCH_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "getTechnologiesByCapabilityIds",
                    operation = @Operation(
                            operationId = "getTechnologiesByCapabilityIds",
                            summary = "Consultar tecnologías asociadas para múltiples capacidades en lote (soporte HU 3)",
                            tags = {"Tecnologías por Capacidad"},
                            parameters = {
                                    @Parameter(in = ParameterIn.QUERY, name = "capabilityIds", description = "IDs de capacidades separados por coma")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Tecnologías consultadas exitosamente")
                            }
                    )
            ),
            @RouterOperation(
                    path = CAPABILITY_TECHNOLOGIES_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.DELETE,
                    beanClass = TechnologyHandlerImpl.class,
                    beanMethod = "deleteTechnologiesByCapabilityId",
                    operation = @Operation(
                            operationId = "deleteTechnologiesByCapabilityId",
                            summary = "Desasociar y eliminar tecnologías huérfanas de una capacidad (soporte HU 6)",
                            tags = {"Tecnologías por Capacidad"},
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "capabilityId", required = true, description = "ID de la capacidad")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Asociaciones y tecnologías sin referencias eliminadas exitosamente")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(TechnologyHandlerImpl technologyHandler) {
        return route(POST(TECHNOLOGIES_PATH), technologyHandler::registerTechnology)
                .andRoute(GET(TECHNOLOGIES_PATH), technologyHandler::getTechnologies)
                .andRoute(POST(CAPABILITY_TECHNOLOGIES_PATH), technologyHandler::associateTechnologiesToCapability)
                .andRoute(GET(CAPABILITY_TECHNOLOGIES_PATH), technologyHandler::getTechnologiesByCapabilityId)
                .andRoute(GET(CAPABILITY_TECHNOLOGIES_BATCH_PATH), technologyHandler::getTechnologiesByCapabilityIds)
                .andRoute(DELETE(CAPABILITY_TECHNOLOGIES_PATH), technologyHandler::deleteTechnologiesByCapabilityId);
    }
}
