package com.sistema.notas.respository.core;

import com.sistema.notas.entity.core.DegreeEnrollment;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.enums.EnrollmentStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DegreeEnrollmentRepository
        extends JpaRepository<DegreeEnrollment, Integer>, JpaSpecificationExecutor<DegreeEnrollment> {

    @Query("SELECT COUNT(de) > 0 FROM DegreeEnrollment de WHERE de.academicCycle.id = :academicCycleId AND de.student.id = :studentId")
    boolean isEnrollmentDuplicated(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("studentId") Integer studentId);

    // verifica que no exista una matricula para el alumno en un rango de fechas
    @Query("SELECT COUNT(de) > 0 FROM DegreeEnrollment de " +
            "WHERE de.student.id = :studentId " +
            "AND de.academicCycle.startDate <= :endDate " +
            "AND de.academicCycle.endDate >= :startDate")
    boolean hasOverlappingEnrollment(
            @Param("studentId") Integer studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 1. Devuelve los IDs de los alumnos que YA están en este grado exacto
    @Query("SELECT de.student.id FROM DegreeEnrollment de WHERE de.academicCycle.id = :academicCycleId AND de.student.id IN :studentIds")
    List<Integer> findDuplicatedStudentIdsInGrade(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("studentIds") List<Integer> studentIds);

    // EXPLICACIÓN: Busca el "contrato" principal. Queremos el registro exacto que
    // dice que
    // este Alumno específico pertenece a este Grado específico, y que su matrícula
    // está Activa.
    // Retorna un Optional porque puede que el alumno no esté matriculado ahí.
    @Query("SELECT de FROM DegreeEnrollment de WHERE de.student.id = :studentId AND de.academicCycle.id = :academicCycleId AND de.status = :status")
    Optional<DegreeEnrollment> findActiveEnrollment(
            @Param("studentId") Integer studentId,
            @Param("academicCycleId") Integer academicCycleId,
            @Param("status") EnrollmentStatus status);

    @Query("SELECT de.academicCycle FROM DegreeEnrollment de " +
            "WHERE de.student.id = :studentId " +
            "AND :date BETWEEN de.academicCycle.startDate AND de.academicCycle.endDate " +
            "AND de.status = :status")
    Optional<AcademicCycle> findCurrentAcademicCycle(
            @Param("studentId") Integer studentId,
            @Param("date") LocalDate date,
            @Param("status") EnrollmentStatus status);

    //
    @Query("SELECT de FROM DegreeEnrollment de " +
            "JOIN FETCH de.academicCycle gd " +
            "JOIN FETCH gd.degree " +
            "JOIN FETCH gd.section " +
            "WHERE de.student.id IN :studentIds " +
            "AND :date BETWEEN de.academicCycle.startDate AND de.academicCycle.endDate " +
            "AND de.status = :status")
    List<DegreeEnrollment> findActiveEnrollmentsByStudentIdsAndDate(
            @Param("studentIds") List<Integer> studentIds,
            @Param("date") LocalDate date,
            @Param("status") EnrollmentStatus status);

    // 2. Devuelve los IDs de los alumnos que YA están matriculados en OTRA sección
    // en ese mismo año
    @Query("SELECT de.student.id FROM DegreeEnrollment de " +
            "WHERE de.academicCycle.startDate <= :endDate " +
            "AND de.academicCycle.endDate >= :startDate " +
            "AND de.student.id IN :studentIds")
    List<Integer> findStudentIdsAlreadyEnrolledInPeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("studentIds") List<Integer> studentIds);

    @Modifying
    @Query("UPDATE DegreeEnrollment de SET de.status = :newEnrollmentStatus WHERE de.academicCycle.id = :academicCycleId AND de.status = :oldEnrollmentStatus")
    void finalizeEnrollmentsByAcademicCycle(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("oldEnrollmentStatus") EnrollmentStatus oldEnrollmentStatus,
            @Param("newEnrollmentStatus") EnrollmentStatus newEnrollmentStatus);

    boolean existsByStudentIdAndAcademicCycleIdAndStatus(Integer studentId, Integer academicCycleId,
            EnrollmentStatus status);

    @Query("SELECT de.student.id FROM DegreeEnrollment de WHERE de.academicCycle.id = :academicCycleId AND de.student.id IN :studentIds AND de.status = :status")
    List<Integer> findValidEnrolledStudentIds(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("studentIds") List<Integer> studentIds,
            @Param("status") EnrollmentStatus status);

    Integer countByAcademicCycleIdAndStatus(Integer academicCycleId, EnrollmentStatus status);

    Page<DegreeEnrollment> findByAcademicCycleId(Integer academicCycleId, Pageable pageable);


    boolean existsByAcademicCycleId(Integer academicCycleId);
}
