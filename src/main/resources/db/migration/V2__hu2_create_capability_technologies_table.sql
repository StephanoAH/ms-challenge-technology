-- HU 2: Registrar capacidades
-- Tabla de relación entre capacidades y tecnologías.
-- La restricción única garantiza que una misma capacidad no tenga tecnologías repetidas.

CREATE TABLE IF NOT EXISTS capability_technologies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_technology BIGINT NOT NULL COMMENT 'Identificador de la tecnología asociada',
    id_capability BIGINT NOT NULL COMMENT 'Identificador de la capacidad asociada',
    CONSTRAINT uk_capability_technology UNIQUE (id_capability, id_technology),
    CONSTRAINT fk_cap_tech_technology
        FOREIGN KEY (id_technology) REFERENCES technologies (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
