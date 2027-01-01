package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.Period;

import com.sistema.notas.entity.enums.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PeriodRespository extends JpaRepository<Period, Integer>, JpaSpecificationExecutor<Period> {

    @Query("SELECT COUNT(p) > 0 FROM Period p WHERE p.startDate <= :endDate AND p.endDate >= :startDate AND p.course.id = :courseId")
    boolean existsOverlappingPeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("courseId") Integer courseId
            );

    @Query("SELECT COUNT(p) > 0 FROM Period p WHERE p.startDate <= :endDate AND p.endDate >= :startDate AND p.id != :periodId AND p.course.id = :courseId")
    boolean existsOverlappingPeriodForUpdate(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("periodId") Integer periodId,
            @Param("courseId") Integer courseId
            );

    // periodos desde grados (AcademicCycle -> Course -> Period)
    // Se usa subconsulta porque Hibernate no admite joins implicitos en UPDATE masivos
    @Modifying
    @Query("UPDATE Period p SET p.status = :newState WHERE p.course.id IN " +
            "(SELECT c.id FROM Course c WHERE c.academicCycle.id = :academicCycleId) AND p.status != :newState")
    void updatePeriodStatusByAcademicCycleId(@Param("academicCycleId") Integer academicCycleId, @Param("newState") StatusEnum newState);

    // periodos desde cursos
    @Modifying
    @Query("UPDATE Period p SET p.status = :newState WHERE p.course.id = :courseId AND p.status != :newState")
    void updatePeriodStatusByCourseId(@Param("courseId") Integer courseId, @Param("newState") StatusEnum newState);

    // Peso ya asignado entre los periodos de un curso (los periodos de un curso suman 100%)
    @Query("SELECT COALESCE(SUM(p.weight), 0.0) FROM Period p " +
            "WHERE p.course.id = :courseId " +
            "AND (:excludePeriodId IS NULL OR p.id != :excludePeriodId)")
    Double getAccumulatedWeight(
            @Param("courseId") Integer courseId,
            @Param("excludePeriodId") Integer excludePeriodId);

    // Validacion inversa: periodos de un curso que quedarian fuera de su nuevo rango
    @Query("SELECT COUNT(p) FROM Period p WHERE p.course.id = :courseId " +
            "AND (p.startDate < :startDate OR p.endDate > :endDate)")
    long countOutsideRangeByCourse(
            @Param("courseId") Integer courseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Validacion inversa: periodos de los cursos de un grado que quedarian fuera de su nuevo rango
    @Query("SELECT COUNT(p) FROM Period p WHERE p.course.academicCycle.id = :academicCycleId " +
            "AND (p.startDate < :startDate OR p.endDate > :endDate)")
    long countOutsideRangeByAcademicCycle(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    boolean existsByIdAndCourseId(Integer id, Integer courseId);

    List<Period> findByCourseId(Integer courseId);

    boolean existsByCourseId(Integer courseId);

    List<Period> findByCourseAcademicCycleIdOrderByStartDateAsc(Integer academicCycleId);

    List<Period> findByCourseIdOrderByStartDateAsc(Integer courseId);

    boolean existsByCourseIdAndNameIgnoreCase(Integer courseId, String name);

    boolean existsByCourseIdAndNameIgnoreCaseAndIdNot(Integer courseId, String name, Integer id);

    // Ciclo + Materia identifican un unico curso raiz (uk_courses_cycle_subject_active); se excluyen los derivados
    List<Period> findByCourseAcademicCycleIdAndCourseSubjectIdAndCourseParentCourseIsNullOrderByStartDateAsc(Integer academicCycleId, Integer subjectId);

    List<Period> findByStatus(StatusEnum status);

}
