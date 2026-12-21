package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.Degree;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface DegreeRespository extends JpaRepository<Degree,Integer>, JpaSpecificationExecutor<Degree> {
    Optional<Degree> findByName(String name);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);
    Optional<Degree> findByCode(String code);
    boolean existsByEducationLevelId(Integer educationLevelId);
    List<Degree> findByEducationLevelIdOrderByCreatedAtAscIdAsc(Integer educationLevelId);
}
