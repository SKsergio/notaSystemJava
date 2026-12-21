package com.sistema.notas.entity.core;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.sistema.notas.entity.AuditableEntity;

@Entity
@Table(name = "evaluation_details", uniqueConstraints = {
        @UniqueConstraint(name = "uk_evaluation_details_eval_student_active",
                columnNames = {"evaluation_id", "student_id", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@SQLDelete(sql = "UPDATE evaluation_details SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class EvaluationDetail extends AuditableEntity{
    // Solo existe para la restriccion unica (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    @Column(name = "grade", nullable = false)
    private Double grade;

    @Column(name = "feedback", length = 255, nullable = true)
    private String feedback;

    // Relación con la Evaluación
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id", nullable = false)
    private Evaluation evaluation;

    // Relación con el Alumno
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
}
