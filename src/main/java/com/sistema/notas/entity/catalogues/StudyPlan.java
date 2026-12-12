package com.sistema.notas.entity.catalogues;

import com.sistema.notas.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;

// Plan de estudios de un nivel educativo (ej. "Básica" version "2027")
@Entity
@Table(name = "study_plans", uniqueConstraints = {
        @UniqueConstraint(name = "uk_study_plans_tenant_name_version_active",
                columnNames = {"tenant_id", "name", "version", "active_key"})
})
@Check(name = "ck_study_plans_effective_range", constraints = "effective_to IS NULL OR effective_to >= effective_from")
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE study_plans SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class StudyPlan extends AuditableEntity {

    // Solo existe para la restriccion unica (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    @Column(name = "name", length = 150, nullable = false)
    private String name;

    @Column(name = "version", length = 30, nullable = false)
    private String version;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    // NULL = el plan sigue vigente
    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "education_level_id", nullable = false)
    private EducationLevel educationLevel;

    // Esquema por defecto del plan; si es NULL se usa el del nivel educativo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "period_scheme_id")
    private PeriodScheme periodScheme;
}
