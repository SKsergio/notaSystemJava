package com.sistema.notas.entity.core;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.sistema.notas.entity.PersonProfile;

import java.util.List;

@Entity
@Table(name = "teachers", uniqueConstraints = {
        @UniqueConstraint(name = "uk_teachers_person_active", columnNames = {"person_id", "active_key"})
})
@AssociationOverride(name = "person",
        joinColumns = @JoinColumn(name = "person_id", nullable = false),
        foreignKey = @ForeignKey(name = "fk_teachers_person"))
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE teachers SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Teacher extends PersonProfile {
    @Column(name ="speciality", length = 20, nullable = false)
    private String speciality;

    @OneToMany(mappedBy = "tutor")
    private List<AcademicCycle> assignedGrades;

    @OneToMany(mappedBy = "teacher")
    private List<Course> assignedCourses;
}
