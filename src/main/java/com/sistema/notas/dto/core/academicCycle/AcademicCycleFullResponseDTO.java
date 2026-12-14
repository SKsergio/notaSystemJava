package com.sistema.notas.dto.core.academicCycle;

import java.time.LocalDate;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.dto.core.teacher.TeacherSimpleResponseDTO;
import com.sistema.notas.entity.enums.StatusEnum;

public record AcademicCycleFullResponseDTO(
    Integer id,
    Integer ability,
    String code,
    Integer totalStudents, 
    Integer availableSlots,
    Integer year,
    LocalDate startDate,
    LocalDate endDate,
    StatusEnum status,
    CatalogueSimpleResponseDTO section,
    CatalogueSimpleResponseDTO degree,
    TeacherSimpleResponseDTO tutor,
    StudyPlanSimpleResponseDTO studyPlan
) {
    
}
