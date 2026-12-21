package com.sistema.notas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.sistema.notas.entity.enums.GenderEnum;

import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import lombok.EqualsAndHashCode;

import java.time.Period;

/**
 * Persona de un colegio (tenant). Cada colegio tiene su propio registro de la persona: nunca se comparte entre
 * tenants. Dentro del colegio, la persona puede tener varios perfiles (Teacher, Manager, Student), que apuntan a
 * este registro por person_id (ver PersonProfile). Lo unico comun entre colegios es el User de login.
 */
@Entity
@Table(name = "people", uniqueConstraints = {
        @UniqueConstraint(name = "uk_people_tenant_dui_active", columnNames = {"tenant_id", "dui", "active_key"})
})
@Getter @Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE people SET active = false WHERE id = ?")
@SQLRestriction("active = true")
public class InstitutionalPerson extends AuditableEntity{

    @Column(name = "first_name", length = 25, nullable = false)
    protected String firstName;

    @Column(name = "second_name", length = 25, nullable = false)
    protected String secondName;

    @Column(name = "first_last_name", length = 25, nullable = false)
    protected String firstLastName;

    @Column(name = "second_last_name", length = 25, nullable = false)
    protected String secondLastName;

    @Column(name = "address", length = 255)
    protected String address;

    @Column(name = "phone_number", length = 15, nullable = false)
    protected String phoneNumber;

    @Column(name = "email", length = 50)
    protected String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 1)
    private GenderEnum gender;

    @Column(name = "route_photo", nullable = false, length = 255)
    private String routePhoto;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "dui", nullable = true, length = 10)
    private String dui;

    // Solo existe para la restriccion unica (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    @Transient
    public Integer getAge() {
        if (this.birthDate == null) {
            return null;
        }
        return Period.between(this.birthDate, LocalDate.now()).getYears();
    }

    @Transient
    public String getfullName() {
        if (this.firstName == null && this.firstLastName == null) {
            return null;
        }
        String completeName = this.firstName + " " + this.firstLastName;
        return completeName;
    }
}
