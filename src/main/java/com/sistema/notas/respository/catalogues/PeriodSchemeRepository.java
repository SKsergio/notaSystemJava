package com.sistema.notas.respository.catalogues;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.sistema.notas.entity.catalogues.PeriodScheme;

public interface PeriodSchemeRepository extends JpaRepository<PeriodScheme, Integer>, JpaSpecificationExecutor<PeriodScheme>{
    Optional<PeriodScheme> findByName(String name);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);
    Optional<PeriodScheme> findByCode(String code);
}
