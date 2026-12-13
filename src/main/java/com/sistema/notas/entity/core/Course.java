package com.sistema.notas.entity.core;

import com.sistema.notas.entity.enums.StatusEnum;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.beans.Transient;
import java.time.LocalDate;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.sistema.notas.entity.AuditableEntity;
import com.sistema.notas.entity.catalogues.Subject;


@Entity
@Table(name = "courses",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_courses_cycle_subject_active",
                columnNames = {"academic_cycle_id", "subject_id", "active_key"})
    }
)
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE courses SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Course extends AuditableEntity{
    // Solo existe para la restriccion unica (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    @Column(name = "valoraty_unity")
    private double valorityUnity;

    //no se enviara del fronted
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusEnum status = StatusEnum.OPEN;

    // Fechas propias del curso (opcionales). Si vienen null, el curso hereda las del AcademicCycle.
    // Usar getEffectiveStartDate()/getEffectiveEndDate() para validar o mostrar.
    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    //muchos cursos pertenecen a un grado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_cycle_id", nullable = false)
    private AcademicCycle academicCycle;

    //muchos cursos pertenecen a una misma materia
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    //muchos Cursos pueden ser impartidos por un profesor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Transient
    public String getName() {
        if (this.subject == null || this.academicCycle.getSection() == null) {
            return null;
        }
        
        return this.subject.getName()  + "-" + this.academicCycle.getCode();
    }

    @Transient
    public String getCode() {
        if (this.academicCycle.getDegree() == null || this.subject == null) {
            return null;
        }
        
        return (this.academicCycle.getCode() +  "-" + this.subject.getCode()).toUpperCase();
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
//        if (this.academicCycle.getDegree() == null || this.subject == null) {
//            return null;
//        }

        return 0;
    }
}


