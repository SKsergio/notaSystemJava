package com.sistema.notas.entity.core;

import com.sistema.notas.entity.enums.StatusEnum;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.sistema.notas.entity.AuditableEntity;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.entity.catalogues.Subject;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE courses SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Course extends AuditableEntity {
    @Column(name = "valoraty_unity")
    private Double valorityUnity;

    // Etiqueta opcional para distinguir cursos de la misma materia
    @Column(name = "label", length = 100)
    private String label;

    // Solo en reposiciones (CourseType.isReinforcement)
    @Column(name = "recovery_percentage")
    private Double recoveryPercentage;

    // no se enviara del fronted
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusEnum status = StatusEnum.OPEN;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "evaluation_mode", length = 150, nullable = true)
    private String evaluationMode;

    @Column(name = "ability")
    private Integer ability;

    // muchos cursos pertenecen a un ciclo;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_cycle_id", nullable = true)
    private AcademicCycle academicCycle;

    // tipo de curso
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_type_id", nullable = false)
    private CourseType courseType;

    // plan de materia
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_plan_subject_id", nullable = true)
    private StudyPlanSubject studyPlanSubject;

    // parent Course
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_course_id", nullable = true)
    private Course parentCourse;

    // muchos cursos pertenecen a una misma materia
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // muchos Cursos pueden ser impartidos por un profesor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    // Materia-Ciclo-Etiqueta; se omiten las partes que no existan
    @Transient
    public String getName() {
        if (this.subject == null) {
            return null;
        }

        return joinParts(this.subject.getName(), this.academicCycle != null ? this.academicCycle.getCode() : null,
                this.label);
    }

    @Transient
    public String getCode() {
        if (this.subject == null) {
            return null;
        }

        return joinParts(this.academicCycle != null ? this.academicCycle.getCode() : null, this.subject.getCode())
                .toUpperCase();
    }

    private static String joinParts(String... parts) {
        return Stream.of(parts)
                .filter(Objects::nonNull)
                .filter(part -> !part.isBlank())
                .collect(Collectors.joining("-"));
    }

    // Año del ciclo; sin ciclo, el de la fecha de inicio del curso
    @Transient
    public Integer getYear() {
        LocalDate start = this.academicCycle != null ? this.academicCycle.getStartDate() : this.startDate;
        return start != null ? start.getYear() : null;
    }

    @Transient
    public LocalDate getEffectiveStartDate() {
        if (this.startDate != null) {
            return this.startDate;
        }
        return this.academicCycle != null ? this.academicCycle.getStartDate() : null;
    }

    @Transient
    public LocalDate getEffectiveEndDate() {
        if (this.endDate != null) {
            return this.endDate;
        }
        return this.academicCycle != null ? this.academicCycle.getEndDate() : null;
    }

    @Transient
    public Integer getTotalStudents() {
        // if (this.academicCycle.getDegree() == null || this.subject == null) {
        // return null;
        // }

        return 0;
    }
}
