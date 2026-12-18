package com.pragma.technology.infrastructure.entrypoints.util;

public final class Constants {
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String X_MESSAGE_ID = "X-Message-Id";
    public static final String TECHNOLOGIES_PATH = "/api/v1/technologies";
    public static final String CAPABILITY_TECHNOLOGIES_BATCH_PATH = "/api/v1/technologies/capabilities";
    public static final String CAPABILITY_TECHNOLOGIES_PATH = "/api/v1/technologies/capabilities/{capabilityId}";
    public static final String TECHNOLOGY_ERROR = "Error procesando solicitud de tecnologías";
}
