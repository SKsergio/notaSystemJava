package com.sistema.notas.entity;

import java.time.LocalDate;

import com.sistema.notas.entity.enums.GenderEnum;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Perfil de una persona dentro de un colegio (Teacher, Manager, Student). Cada perfil tiene su propio id y apunta
 * a la persona por person_id, asi la misma persona puede ser, por ejemplo, docente y encargada en el mismo colegio
 * sin duplicar sus datos. Cada tabla de perfil tiene un UNIQUE (person_id, active_key): una persona tiene a lo sumo
 * un perfil activo de cada tipo.
 *
 * Los getters de datos personales delegan en la persona; son de solo lectura (los datos se cambian en la persona,
 * ver PersonService). Existen para que mappers y servicios lean igual que cuando el perfil era la persona.
 */
@MappedSuperclass
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public abstract class PersonProfile extends AuditableEntity {

    // El nombre de la FK se define en cada perfil con @AssociationOverride
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    @EqualsAndHashCode.Exclude
    protected InstitutionalPerson person;

    // Solo existe para la restriccion unica (ver AuditableEntity.ACTIVE_KEY_DEFINITION)
    @Column(name = "active_key", insertable = false, updatable = false, columnDefinition = ACTIVE_KEY_DEFINITION)
    private Integer activeKey;

    // No agregar getPersonId(): Spring Data lo tomaria como propiedad al resolver findByPersonId y fallaria
    // (no es un atributo JPA). Usar getPerson().getId().

    public String getFirstName() {
        return person != null ? person.getFirstName() : null;
    }

    public String getSecondName() {
        return person != null ? person.getSecondName() : null;
    }

    public String getFirstLastName() {
        return person != null ? person.getFirstLastName() : null;
    }

    public String getSecondLastName() {
        return person != null ? person.getSecondLastName() : null;
    }

    public String getAddress() {
        return person != null ? person.getAddress() : null;
    }

    public String getPhoneNumber() {
        return person != null ? person.getPhoneNumber() : null;
    }

    public String getEmail() {
        return person != null ? person.getEmail() : null;
    }

    public GenderEnum getGender() {
        return person != null ? person.getGender() : null;
    }

    public String getRoutePhoto() {
        return person != null ? person.getRoutePhoto() : null;
    }

    public LocalDate getBirthDate() {
        return person != null ? person.getBirthDate() : null;
    }

    public String getDui() {
        return person != null ? person.getDui() : null;
    }

    public Integer getAge() {
        return person != null ? person.getAge() : null;
    }

    public String getfullName() {
        return person != null ? person.getfullName() : null;
    }
}
