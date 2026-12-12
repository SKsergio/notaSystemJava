package com.sistema.notas.entity.catalogues;

import com.sistema.notas.entity.AbstractCatalogo;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "period_schemes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_period_schemes_tenant_code_active", columnNames = {"tenant_id", "code", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE period_schemes SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class PeriodScheme extends AbstractCatalogo {}
