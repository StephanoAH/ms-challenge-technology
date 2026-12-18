-- HU 1: Registrar tecnologías
-- Creación inicial del catálogo de tecnologías con nombre único (máx. 50 caracteres)
-- y descripción obligatoria (máx. 90 caracteres).

CREATE TABLE IF NOT EXISTS technologies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT 'Nombre único de la tecnología',
    description VARCHAR(90) NOT NULL COMMENT 'Descripción breve de la tecnología',
    CONSTRAINT uk_technologies_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
