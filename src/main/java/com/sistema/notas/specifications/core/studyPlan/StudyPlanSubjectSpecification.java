package com.sistema.notas.specifications.core.studyPlan;

import com.sistema.notas.entity.core.StudyPlanSubject;
import org.springframework.data.jpa.domain.Specification;

public class StudyPlanSubjectSpecification {

    private StudyPlanSubjectSpecification() {
    }

    // busca por nombre/codigo de la materia, nombre del grado o nombre del tipo de curso
    public static Specification<StudyPlanSubject> search(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("subject").get("name")), pattern),
                    cb.like(cb.lower(root.get("subject").get("code")), pattern),
                    cb.like(cb.lower(root.get("degree").get("name")), pattern),
                    cb.like(cb.lower(root.get("courseType").get("name")), pattern));
        };
    }

    public static Specification<StudyPlanSubject> byStudyPlan(Integer studyPlanId) {
        return (root, query, cb) -> studyPlanId == null
                ? cb.conjunction()
                : cb.equal(root.get("studyPlan").get("id"), studyPlanId);
    }

    public static Specification<StudyPlanSubject> byDegree(Integer degreeId) {
        return (root, query, cb) -> degreeId == null
                ? cb.conjunction()
                : cb.equal(root.get("degree").get("id"), degreeId);
    }
}
