package com.sistema.notas.specifications.core.people;

import org.springframework.data.jpa.domain.Specification;

//ya no se va utilizar para buscar epor search
public class TeacherSpecification {
    //filtro para search
    public static <Teacher> Specification<Teacher> searchContains(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }

            String value = "%" + search.toUpperCase() + "%";

            return cb.or(
                    cb.like(cb.upper(root.get("person").get("firstName")), value),
                    cb.like(cb.upper(root.get("person").get("secondName")), value),
                    cb.like(cb.upper(root.get("person").get("firstLastName")), value),
                    cb.like(cb.upper(root.get("person").get("secondLastName")), value),
                    cb.like(cb.upper(root.get("person").get("email")), value),
                    cb.like(cb.upper(root.get("person").get("phoneNumber")), value));
        };
    }
}
