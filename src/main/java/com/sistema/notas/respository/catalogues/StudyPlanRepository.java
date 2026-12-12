package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Integer>, JpaSpecificationExecutor<StudyPlan> {

    boolean existsByNameIgnoreCaseAndVersionIgnoreCase(String name, String version);

    boolean existsByNameIgnoreCaseAndVersionIgnoreCaseAndIdNot(String name, String version, Integer id);

    boolean existsByEducationLevelId(Integer educationLevelId);

    boolean existsByPeriodSchemeId(Integer periodSchemeId);

    List<StudyPlan> findByEducationLevelIdOrderByEffectiveFromDesc(Integer educationLevelId);

    List<StudyPlan> findAllByOrderByEffectiveFromDesc();
}
