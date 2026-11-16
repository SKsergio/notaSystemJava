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
    
    @Query("SELECT COUNT(c) > 0 FROM Course c WHERE c.subject.id = :subjectId AND c.gradeDetail.id = :gradeDetailId")
    boolean isCourseDuplicated(
            @Param("subjectId") Integer subcjectId, 
            @Param("gradeDetailId") Integer gradeDetailId
    );

    @Query("SELECT COUNT(c) > 0 FROM Course c WHERE c.subject.id = :subjectId AND c.gradeDetail.id = :gradeDetailId AND c.id != :courseId")
    boolean isCourseDuplicatedForUpdate(
            @Param("subjectId") Integer subcjectId, 
            @Param("gradeDetailId") Integer gradeDetailId, 
            @Param("courseId") Integer courseId
    );

    @Modifying
    @Query("UPDATE Course c SET c.status = :newState WHERE c.gradeDetail.id = :gradeDetailId AND c.status != :newState")
    void updateCourseStatusByGradeDetailId(@Param("gradeDetailId") Integer gradeDetailId, @Param("newState") StatusEnum newState);

    // Cursos con fechas PROPIAS que quedarian fuera de un nuevo rango del grado
    @Query("SELECT COUNT(c) FROM Course c WHERE c.gradeDetail.id = :gradeDetailId AND (" +
            "COALESCE(c.startDate, :startDate) < :startDate OR " +
            "COALESCE(c.endDate, :endDate) > :endDate OR " +
            "COALESCE(c.startDate, :startDate) > COALESCE(c.endDate, :endDate))")
    long countOutsideRangeByGradeDetail(
            @Param("gradeDetailId") Integer gradeDetailId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<Course> findByGradeDetailId(Integer gradeDetailId);
    List<Course> findByTeacherId(Integer teacherId);
    List<Course> findByStatus(Integer status);

    boolean existsByGradeDetailId(Integer gradeDetailId);
    boolean existsBySubjectId(Integer subjectId);

}
