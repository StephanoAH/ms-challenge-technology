package com.pragma.technology.infrastructure.adapters.persistenceadapter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "capability_technologies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CapabilityTechnologyEntity {

    @Id
    private Long id;

    @Column("id_technology")
    private Long idTechnology;

    @Column("id_capability")
    private Long idCapability;
}
