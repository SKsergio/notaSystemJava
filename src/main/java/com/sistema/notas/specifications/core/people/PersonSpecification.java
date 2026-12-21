package com.sistema.notas.specifications.core.people;

import com.sistema.notas.entity.InstitutionalPerson;
import com.sistema.notas.entity.PersonProfile;

import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

public class PersonSpecification {
    // Busca en los datos de la persona de un perfil (Teacher, Manager, Student)
    public static <T extends PersonProfile> Specification<T> searchContains(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }

            String value = "%" + search.toUpperCase() + "%";
            Path<InstitutionalPerson> person = root.get("person");

            return cb.or(
                    cb.like(cb.upper(person.get("firstName")), value),
                    cb.like(cb.upper(person.get("secondName")), value),
                    cb.like(cb.upper(person.get("firstLastName")), value),
                    cb.like(cb.upper(person.get("secondLastName")), value),
                    cb.like(cb.upper(person.get("email")), value),
                    cb.like(cb.upper(person.get("phoneNumber")), value)
            );
        };
    }
}
