-- HU 3, HU 5 y HU 6: Listar capacidades/bootcamps y eliminar tecnologías sin referencias
-- Se agregan índices para consultar ágilmente las tecnologías por capacidad
-- y verificar si una tecnología sigue referenciada por otra capacidad antes de eliminarla.

ALTER TABLE capability_technologies
    ADD INDEX idx_cap_tech_capability (id_capability),
    ADD INDEX idx_cap_tech_technology (id_technology);
