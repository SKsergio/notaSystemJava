package com.sistema.notas.specifications.catalogue;

import com.sistema.notas.entity.catalogues.PeriodSchemeItem;
import org.springframework.data.jpa.domain.Specification;

public class PeriodSchemeItemSpecification {

    private PeriodSchemeItemSpecification() {
    }

    // busca por nombre del item o por el nombre de su esquema
    public static Specification<PeriodSchemeItem> search(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("periodScheme").get("name")), pattern));
        };
    }

    public static Specification<PeriodSchemeItem> byPeriodScheme(Integer periodSchemeId) {
        return (root, query, cb) -> periodSchemeId == null
                ? cb.conjunction()
                : cb.equal(root.get("periodScheme").get("id"), periodSchemeId);
    }
}
