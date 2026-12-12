package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.CourseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CourseTypeRepository extends JpaRepository<CourseType, Integer>, JpaSpecificationExecutor<CourseType> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Integer id);
}
