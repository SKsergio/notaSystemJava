package com.sistema.notas.specifications.catalogue;

import org.springframework.data.jpa.domain.Specification;

import com.sistema.notas.entity.catalogues.Period;

public class PeriodSpecification {

    private PeriodSpecification() {
    }

    // busca por nombre del periodo o por la materia del curso (Course.name es @Transient)
    public static Specification<Period> search(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("course").get("subject").get("name")), pattern));
        };
    }

    public static Specification<Period> byCourse(Integer courseId) {
        return (root, query, cb) -> courseId == null
                ? cb.conjunction()
                : cb.equal(root.get("course").get("id"), courseId);
    }
}
