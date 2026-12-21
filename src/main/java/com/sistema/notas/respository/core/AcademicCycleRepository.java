package com.sistema.notas.respository.core;

import com.sistema.notas.entity.core.AcademicCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface AcademicCycleRepository extends JpaRepository<AcademicCycle, Integer>, JpaSpecificationExecutor<AcademicCycle> {

    @Query("""
            SELECT COUNT(gd) > 0 FROM AcademicCycle gd
            WHERE gd.degree.id = :degreeId
              AND gd.section.id = :sectionId
              AND gd.startDate <= :endDate
              AND gd.endDate >= :startDate
            """)
    boolean existsOverlappingAcademicCycle(
            @Param("degreeId") Integer degreeId,
            @Param("sectionId") Integer sectionId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT COUNT(gd) > 0 FROM AcademicCycle gd
            WHERE gd.degree.id = :degreeId
              AND gd.section.id = :sectionId
              AND gd.startDate <= :endDate
              AND gd.endDate >= :startDate
              AND gd.id != :academicCycleId
            """)
    boolean existsOverlappingAcademicCycleForUpdate(
            @Param("degreeId") Integer degreeId,
            @Param("sectionId") Integer sectionId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("academicCycleId") Integer academicCycleId);

    boolean existsByDegreeId(Integer degreeId);
    boolean existsBySectionId(Integer sectionId);
    boolean existsByStudyPlanId(Integer studyPlanId);
}
