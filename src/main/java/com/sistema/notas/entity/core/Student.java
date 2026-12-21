package com.sistema.notas.entity.core;

import com.sistema.notas.entity.PersonProfile;

import jakarta.persistence.AssociationOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(name = "uk_students_person_active", columnNames = {"person_id", "active_key"})
})
@AssociationOverride(name = "person",
        joinColumns = @JoinColumn(name = "person_id", nullable = false),
        foreignKey = @ForeignKey(name = "fk_students_person"))
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE students SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Student extends PersonProfile {
    @Column(name ="carnet", nullable = false, length = 10)
    private String carnet;
}
