package com.sistema.notas.entity.core;


import com.sistema.notas.entity.AuditableEntity;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.catalogues.Subject;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

// Materia que forma parte de un plan de estudios para un grado concreto (malla curricular)
@Entity
@Table(name = "study_plan_subjects", uniqueConstraints = {
        @UniqueConstraint(name = "uk_study_plan_subjects_plan_degree_subject_active",
                columnNames = {"tenant_id", "study_plan_id", "degree_id", "subject_id", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE study_plan_subjects SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class StudyPlanSubject extends AuditableEntity{

    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    @Column(name = "credit_units")
    private Integer creditUnits;

    @Column(name = "weekly_hours")
    private Integer weeklyHours;

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_plan_id", nullable = false)
    private StudyPlan studyPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "degree_id", nullable = false)
    private Degree degree;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    //tipo de curso
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_type_id", nullable = false)
    private CourseType courseType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "period_scheme_id")
    private PeriodScheme periodScheme;

    @Transient
    public String getName() {
        if (this.subject == null || this.studyPlan.getName() == null || this.studyPlan.getVersion() == null) {
            return null;
        }
        
        return this.subject.getName()  + "-" + this.studyPlan.getName() + "-" + this.studyPlan.getVersion();
    }

}
