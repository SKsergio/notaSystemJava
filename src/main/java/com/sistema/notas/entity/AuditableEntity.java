package com.sistema.notas.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.TenantId;

@MappedSuperclass
@Getter @Setter
@EqualsAndHashCode(callSuper = true)
public class AuditableEntity extends GlobalAuditableEntity {

    /**
     * Definicion de la columna generada "active_key": 1 si el registro esta activo, NULL si fue borrado logicamente.
     * Se incluye en las restricciones UNIQUE para que solo apliquen entre registros activos
     * (PostgreSQL permite varios NULL en un UNIQUE), asi un registro borrado no bloquea volver a crearlo.
     * Usar con insertable = false, updatable = false: la calcula PostgreSQL, nunca la aplicacion.
     */
    public static final String ACTIVE_KEY_DEFINITION = "INTEGER GENERATED ALWAYS AS (CASE WHEN active THEN 1 ELSE NULL END) STORED";
    //multi empresa o institucion
    @TenantId
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
}
