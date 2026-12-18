package com.pragma.technology.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TechnicalMessage {

    INTERNAL_ERROR("500", "Ocurrió un error interno, por favor intente nuevamente", ""),
    INTERNAL_ERROR_IN_ADAPTERS("500", "Ocurrió un error al comunicarse con la base de datos, por favor intente nuevamente", ""),
    INVALID_REQUEST("400", "Solicitud inválida, por favor verifique los datos enviados", ""),
    INVALID_PARAMETERS("400", "Parámetros inválidos, por favor verifique los datos enviados", ""),
    TECHNOLOGY_CREATED("201", "Tecnología creada exitosamente", ""),
    TECHNOLOGIES_FOUND("200", "Tecnologías consultadas exitosamente", ""),
    CAPABILITY_TECHNOLOGIES_ASSOCIATED("201", "Tecnologías asociadas exitosamente a la capacidad", ""),
    CAPABILITY_TECHNOLOGIES_DELETED("200", "Asociaciones y tecnologías sin referencias eliminadas exitosamente", ""),
    TECHNOLOGY_ALREADY_EXISTS("409", "El nombre de la tecnología ya se encuentra registrado", "name"),
    TECHNOLOGY_NAME_REQUIRED("400", "El nombre de la tecnología es obligatorio", "name"),
    TECHNOLOGY_NAME_MAX_LENGTH("400", "El nombre de la tecnología no puede superar los 50 caracteres", "name"),
    TECHNOLOGY_DESCRIPTION_REQUIRED("400", "La descripción de la tecnología es obligatoria", "description"),
    TECHNOLOGY_DESCRIPTION_MAX_LENGTH("400", "La descripción de la tecnología no puede superar los 90 caracteres", "description"),
    INVALID_CAPABILITY_ID("400", "El identificador de la capacidad es inválido", "capabilityId"),
    TECHNOLOGY_IDS_REQUIRED("400", "Debe proporcionar al menos un identificador de tecnología", "technologyIds"),
    DUPLICATE_TECHNOLOGY_IDS("400", "No se permiten tecnologías repetidas", "technologyIds"),
    TECHNOLOGY_NOT_FOUND("404", "Una o más tecnologías no existen en el sistema", "technologyIds");

    private final String code;
    private final String message;
    private final String param;
}
