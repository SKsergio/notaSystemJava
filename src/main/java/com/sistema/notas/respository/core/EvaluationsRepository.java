package com.sistema.notas.respository.core;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.entity.enums.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sistema.notas.entity.core.Evaluation;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EvaluationsRepository
        extends JpaRepository<Evaluation, Integer>, JpaSpecificationExecutor<Evaluation> {

    // Evaluation -> Period -> Course
    List<Evaluation> findByPeriodCourseId(Integer courseId);
    boolean existsByName(String name);
    List<Evaluation> findByStatus(StatusEnum status);

    // evaluaciones de periodos
    @Modifying
    @Query("UPDATE Evaluation e SET e.status = :newState WHERE e.period.id = :periodId AND e.status != :newState")
    void updateEvaluationStatusByPeriodId(@Param("periodId") Integer periodId, @Param("newState") StatusEnum newState);

    // evaluaciones desde grados (AcademicCycle -> Course -> Period -> Evaluation)
    @Modifying
    @Query("UPDATE Evaluation e SET e.status = :newState WHERE e.period.id IN " +
            "(SELECT p.id FROM Period p WHERE p.course.academicCycle.id = :academicCycleId) AND e.status != :newState")
    void updateEvaluationStatusByAcademicCycleId(@Param("academicCycleId") Integer academicCycleId, @Param("newState") StatusEnum newState);

    // evaluaciones desde cursos (Course -> Period -> Evaluation)
    @Modifying
    @Query("UPDATE Evaluation e SET e.status = :newState WHERE e.period.id IN " +
            "(SELECT p.id FROM Period p WHERE p.course.id = :courseId) AND e.status != :newState")
    void updateEvaluationStatusByCourseId(@Param("courseId") Integer courseId, @Param("newState") StatusEnum newState);

    // Porcentaje ya asignado dentro de un periodo (las evaluaciones de un periodo suman 100%)
    @Query("SELECT COALESCE(SUM(e.percentage), 0.0) FROM Evaluation e " +
            "WHERE e.period.id = :periodId " +
            "AND (:excludeEvaluationId IS NULL OR e.id != :excludeEvaluationId)")
    Double getAccumulatedPercentage(
            @Param("periodId") Integer periodId,
            @Param("excludeEvaluationId") Integer excludeEvaluationId);

    // Porcentaje del CURSO ya evaluado, ponderado por el peso de cada periodo
    @Query("SELECT COALESCE(SUM(e.percentage * p.weight / 100.0), 0.0) FROM Evaluation e JOIN e.period p " +
            "WHERE p.course.id = :courseId AND e.status = :status")
    Double getEvaluatedPercentageByCourse(
            @Param("courseId") Integer courseId,
            @Param("status") StatusEnum status);

    // Validacion inversa: evaluaciones de un periodo que quedarian fuera de su nuevo rango
    @Query("SELECT COUNT(e) FROM Evaluation e WHERE e.period.id = :periodId " +
            "AND (e.startDate < :startDate OR e.endDate > :endDate)")
    long countOutsideRangeByPeriod(
            @Param("periodId") Integer periodId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    boolean existsByPeriodId(Integer periodId);

    boolean existsByPeriodIdAndNameIgnoreCase(Integer periodId, String name);

    boolean existsByPeriodIdAndNameIgnoreCaseAndIdNot(Integer periodId, String name, Integer id);
}
