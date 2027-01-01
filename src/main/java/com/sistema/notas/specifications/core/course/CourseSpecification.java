package com.sistema.notas.specifications.core.course;

import com.sistema.notas.entity.core.Course;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class CourseSpecification {

    public static Specification<Course> search(String keyword) {
        return (Root<Course> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + keyword.toLowerCase() + "%";

            // Buscamos en las tablas relacionadas porque el nombre del curso se calcula a partir de ellas
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("subject").get("name")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("teacher").get("person").get("firstName")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("teacher").get("person").get("firstLastName")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("evaluationMode")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("label")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.join("courseType").get("name")), searchPattern)
            );
        };
    }
}