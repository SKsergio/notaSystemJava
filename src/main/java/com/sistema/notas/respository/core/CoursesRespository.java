package com.sistema.notas.respository.core;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.entity.enums.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sistema.notas.entity.core.Course;

public interface CoursesRespository extends JpaRepository<Course, Integer>, JpaSpecificationExecutor<Course>{
    
    // Solo cursos raiz: los derivados (con curso padre) pueden repetir la materia en el ciclo
    @Query("SELECT COUNT(c) > 0 FROM Course c WHERE c.subject.id = :subjectId AND c.academicCycle.id = :academicCycleId AND c.parentCourse IS NULL")
    boolean isCourseDuplicated(
            @Param("subjectId") Integer subcjectId, 
            @Param("academicCycleId") Integer academicCycleId
    );

    @Query("SELECT COUNT(c) > 0 FROM Course c WHERE c.subject.id = :subjectId AND c.academicCycle.id = :academicCycleId AND c.parentCourse IS NULL AND c.id != :courseId")
    boolean isCourseDuplicatedForUpdate(
            @Param("subjectId") Integer subcjectId, 
            @Param("academicCycleId") Integer academicCycleId, 
            @Param("courseId") Integer courseId
    );

    @Modifying
    @Query("UPDATE Course c SET c.status = :newState WHERE c.academicCycle.id = :academicCycleId AND c.status != :newState")
    void updateCourseStatusByAcademicCycleId(@Param("academicCycleId") Integer academicCycleId, @Param("newState") StatusEnum newState);

    // Cursos con fechas PROPIAS que quedarian fuera de un nuevo rango del grado
    @Query("SELECT COUNT(c) FROM Course c WHERE c.academicCycle.id = :academicCycleId AND (" +
            "COALESCE(c.startDate, :startDate) < :startDate OR " +
            "COALESCE(c.endDate, :endDate) > :endDate OR " +
            "COALESCE(c.startDate, :startDate) > COALESCE(c.endDate, :endDate))")
    long countOutsideRangeByAcademicCycle(
            @Param("academicCycleId") Integer academicCycleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<Course> findByAcademicCycleId(Integer academicCycleId);
    List<Course> findByTeacherId(Integer teacherId);
    List<Course> findByStatus(StatusEnum status);

    boolean existsByAcademicCycleId(Integer academicCycleId);
    boolean existsBySubjectId(Integer subjectId);
    boolean existsByCourseTypeId(Integer courseTypeId);
    boolean existsByStudyPlanSubjectId(Integer studyPlanSubjectId);
    boolean existsByParentCourseId(Integer parentCourseId);

}
