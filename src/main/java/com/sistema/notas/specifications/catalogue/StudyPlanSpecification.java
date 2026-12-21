package com.sistema.notas.specifications.catalogue;

import com.sistema.notas.entity.catalogues.StudyPlan;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class StudyPlanSpecification {

    private StudyPlanSpecification() {
    }

    // busca por nombre, version o nombre del nivel educativo
    public static Specification<StudyPlan> search(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("version")), pattern),
                    cb.like(cb.lower(root.get("educationLevel").get("name")), pattern));
        };
    }

    public static Specification<StudyPlan> byEducationLevel(Integer educationLevelId) {
        return (root, query, cb) -> educationLevelId == null
                ? cb.conjunction()
                : cb.equal(root.get("educationLevel").get("id"), educationLevelId);
    }

    // onlyCurrent = true: planes vigentes hoy (effective_from <= hoy y effective_to NULL o >= hoy)
    public static Specification<StudyPlan> onlyCurrent(Boolean onlyCurrent) {
        return (root, query, cb) -> {
            if (onlyCurrent == null || !onlyCurrent) {
                return cb.conjunction();
            }
            LocalDate today = LocalDate.now();
            return cb.and(
                    cb.lessThanOrEqualTo(root.get("effectiveFrom"), today),
                    cb.or(
                            cb.isNull(root.get("effectiveTo")),
                            cb.greaterThanOrEqualTo(root.get("effectiveTo"), today)));
        };
    }
}
