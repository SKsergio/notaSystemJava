package com.sistema.notas.entity;

import jakarta.persistence.*;
import lombok.Data;

@MappedSuperclass//sera un molde, o clase abstracta
@Data
public class AbstractCatalogo extends AuditableEntity{

    @Column(name = "name", length = 100, nullable = false)
    protected String name;

    @Column(name = "code", nullable = false, length = 25)
    protected String code;

    // Solo existe para la restriccion unica de Degree/Section/Subject (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;
}
