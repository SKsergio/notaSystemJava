package com.sistema.notas.specifications.core.degree;

import com.sistema.notas.entity.core.AcademicCycle;
import org.springframework.data.jpa.domain.Specification;

public class AcademicCycleSpecification {

    public static Specification<AcademicCycle> search(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    // degree y section heredan 'name' de AbstractCatalogo
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("degree").get("name")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("section").get("name")), searchPattern),

                    // Asegúrate de que en Teacher.java los campos sean firstName y firstLastName
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tutor").get("person").get("firstName")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tutor").get("person").get("firstLastName")), searchPattern)
            );
        };
    }
}