package com.sistema.notas.mapper.core;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleEditResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleFullResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleRequestDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleResponseDTO;
import com.sistema.notas.dto.core.teacher.TeacherSimpleResponseDTO;
import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.Section;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Teacher;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AcademicCycleMapper {

    // 1. DE ENTIDAD A RESPONSE (Salida de datos - Aplanamiento)
    @Mapping(source = "section.name", target = "sectionName")
    @Mapping(source = "degree.name", target = "degreeName")
    @Mapping(source = "tutor.fullName", target = "tutorName")
    @Mapping(target = "studyPlanName", expression = "java(studyPlanLabel(entity.getStudyPlan()))")
    AcademicCycleResponseDTO toResponse(AcademicCycle entity);

    // 2. DE REQUEST A ENTIDAD (Entrada de datos)
    @Mapping(target = "degree", ignore = true)
    @Mapping(target = "section", ignore = true)
    @Mapping(target = "tutor", ignore = true)
    @Mapping(target = "studyPlan", ignore = true)
    AcademicCycle toEntity(AcademicCycleRequestDTO requestDTO);

    // 3. ACTUALIZACIÓN DE ENTIDAD EXISTENTE
    @Mapping(target = "degree", ignore = true)
    @Mapping(target = "section", ignore = true)
    @Mapping(target = "tutor", ignore = true)
    @Mapping(target = "studyPlan", ignore = true)
    void updateEntityFromDTO(AcademicCycleRequestDTO requestDTO, @MappingTarget AcademicCycle academicCycle);

    //sacar solo las fechas
    DateRangeAvailableDTO toDateRangeAvailableDTO(AcademicCycle academicCycle);

    @Mapping(source = "section.id", target = "sectionId")
    @Mapping(source = "degree.id", target = "degreeId")
    @Mapping(source = "tutor.id", target = "tutorId")
    @Mapping(source = "studyPlan.id", target = "studyPlanId")
    AcademicCycleEditResponseDTO toEditResponseDTO(AcademicCycle entity);

    AcademicCycleFullResponseDTO toFullResponseDTO(AcademicCycle entity, Integer totalStudents, Integer availableSlots);

    default CatalogueSimpleResponseDTO mapDegreeToSimpleDTO(Degree degree) {
        if (degree == null)
            return null;
        return new CatalogueSimpleResponseDTO(degree.getId(), degree.getName());
    }

    default CatalogueSimpleResponseDTO mapSectionToSimpleDTO(Section section) {
        if (section == null)
            return null;
        return new CatalogueSimpleResponseDTO(section.getId(), section.getName());
    }

    default TeacherSimpleResponseDTO mapTeacherToSimpleDTO(Teacher tutor) {
        if (tutor == null)
            return null;
        return new TeacherSimpleResponseDTO(tutor.getId(), tutor.getPerson().getId(), tutor.getfullName(),
                tutor.getEmail(), tutor.getRoutePhoto(), tutor.getAge(), tutor.getDui());
    }

    default StudyPlanSimpleResponseDTO mapStudyPlanToSimpleDTO(StudyPlan studyPlan) {
        if (studyPlan == null)
            return null;
        return new StudyPlanSimpleResponseDTO(studyPlan.getId(), studyPlan.getName(), studyPlan.getVersion(),
                studyPlan.getEducationLevel() != null ? studyPlan.getEducationLevel().getId() : null);
    }

    // "Básica (2027)"
    default String studyPlanLabel(StudyPlan studyPlan) {
        if (studyPlan == null)
            return null;
        return studyPlan.getName() + " (" + studyPlan.getVersion() + ")";
    }
}
