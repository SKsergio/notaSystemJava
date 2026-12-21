package com.sistema.notas.specifications.catalogue;

import com.sistema.notas.entity.catalogues.EducationLevel;
import org.springframework.data.jpa.domain.Specification;

public class EducationLevelSpecification {

    private EducationLevelSpecification() {
    }

    public static Specification<EducationLevel> byPeriodScheme(Integer periodSchemeId) {
        return (root, query, cb) -> periodSchemeId == null
                ? cb.conjunction()
                : cb.equal(root.get("periodScheme").get("id"), periodSchemeId);
    }
}
