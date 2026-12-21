package com.sistema.notas.entity.core;

import com.sistema.notas.entity.PersonProfile;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

@Entity
@Table(name = "managers", uniqueConstraints = {
        @UniqueConstraint(name = "uk_managers_person_active", columnNames = {"person_id", "active_key"})
})
@AssociationOverride(name = "person",
        joinColumns = @JoinColumn(name = "person_id", nullable = false),
        foreignKey = @ForeignKey(name = "fk_managers_person"))
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE managers SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class Manager extends PersonProfile {

    @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY)
    private List<ManagerStudents> studentRelations;
}
