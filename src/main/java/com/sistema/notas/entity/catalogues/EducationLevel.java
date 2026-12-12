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
@Table(name = "education_levels", uniqueConstraints = {
        @UniqueConstraint(name = "uk_education_levels_tenant_code_active", columnNames = {"tenant_id", "code", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE education_levels SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class EducationLevel extends AbstractCatalogo {

    @Column(name = "uses_study_plan", nullable = false)
    private Boolean usesStudyPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_period_scheme_id", nullable = false)
    private PeriodScheme periodScheme;
}
