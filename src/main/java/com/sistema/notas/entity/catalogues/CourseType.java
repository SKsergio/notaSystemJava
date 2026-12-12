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
@Table(name = "course_types", uniqueConstraints = {
        @UniqueConstraint(name = "uk_course_types_tenant_code_active", columnNames = {"tenant_id", "code", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE course_types SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class CourseType extends AbstractCatalogo {

    @Column(name = "require_cycle", nullable = false)
    private Boolean requireCycle;

    @Column(name = "is_reinforcement", nullable = false)
    private Boolean isReinforcement;

    @Column(name = "default_evaluation_mode", length = 50, nullable = false)
    private String defaultEvaluationMode;

    @Column(name = "issues_certificate", nullable = false)
    private Boolean issuesCertificate;
}
