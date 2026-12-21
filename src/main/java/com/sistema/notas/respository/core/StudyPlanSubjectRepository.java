package com.sistema.notas.respository.core;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sistema.notas.entity.core.StudyPlanSubject;

import java.util.List;

public interface StudyPlanSubjectRepository extends JpaRepository<StudyPlanSubject, Integer>, JpaSpecificationExecutor<StudyPlanSubject>{

    // una materia solo puede estar una vez por plan + grado
    boolean existsByStudyPlanIdAndDegreeIdAndSubjectId(Integer studyPlanId, Integer degreeId, Integer subjectId);

    boolean existsByStudyPlanIdAndDegreeIdAndSubjectIdAndIdNot(Integer studyPlanId, Integer degreeId, Integer subjectId, Integer id);

    // validaciones antes de eliminar catalogos relacionados
    boolean existsByStudyPlanId(Integer studyPlanId);

    boolean existsByDegreeId(Integer degreeId);

    boolean existsBySubjectId(Integer subjectId);

    boolean existsByCourseTypeId(Integer courseTypeId);

    boolean existsByPeriodSchemeId(Integer periodSchemeId);

    // selects: filtros opcionales (null = sin filtro)
    List<StudyPlanSubject> findByStudyPlanId(Integer studyPlanId, Sort sort);

    List<StudyPlanSubject> findByStudyPlanIdAndDegreeId(Integer studyPlanId, Integer degreeId, Sort sort);
}
