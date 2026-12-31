package com.sistema.notas.entity.catalogues;

import com.sistema.notas.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;


@Entity
@Table(name = "period_scheme_items")
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE period_scheme_items SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class PeriodSchemeItem extends AuditableEntity {

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Column(name = "weight", nullable = false)
    private Double weight;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "period_scheme_id", nullable = false)
    private PeriodScheme periodScheme;
}
