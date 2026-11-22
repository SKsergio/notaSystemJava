package com.sistema.notas.entity.catalogues;

import com.sistema.notas.entity.AuditableEntity;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.enums.StatusEnum;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;

@Entity
@Table(name = "periods")
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE periods SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Period extends AuditableEntity {
    // Nombre visible del periodo (ej. "Trimestre I"); unico dentro del curso, se valida en PeriodServiceImpl
    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusEnum status = StatusEnum.OPEN;

    // Peso de este periodo dentro del promedio final del curso (ej. 30.0 = 30%)
    @Column(name = "weight", nullable = false)
    private Double weight;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    //muchos periodos pertenecen a un Curso.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
