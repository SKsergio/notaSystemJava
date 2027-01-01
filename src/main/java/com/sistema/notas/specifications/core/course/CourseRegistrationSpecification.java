package com.sistema.notas.specifications.core.course;

import org.springframework.data.jpa.domain.Specification;

import com.sistema.notas.entity.core.CourseRegistration;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class CourseRegistrationSpecification {
    public static Specification<CourseRegistration> search(String keyword) {
        return (Root<CourseRegistration> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + keyword.toLowerCase() + "%";

            // El nombre del estudiante y el del curso se calculan (@Transient): se busca en las columnas que los forman
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("student").get("person").get("firstLastName")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("student").get("person").get("firstName")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("course").get("subject").get("name")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("course").get("label")), searchPattern)
            );
        };
    }
}
