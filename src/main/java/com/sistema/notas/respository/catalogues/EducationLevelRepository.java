package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.EducationLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EducationLevelRepository extends JpaRepository<EducationLevel, Integer>, JpaSpecificationExecutor<EducationLevel> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Integer id);

    boolean existsByPeriodSchemeId(Integer periodSchemeId);
}
