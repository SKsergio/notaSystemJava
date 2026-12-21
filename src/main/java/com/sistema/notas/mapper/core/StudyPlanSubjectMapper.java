package com.sistema.notas.mapper.core;

import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectEditResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectRequestDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectSimpleResponseDTO;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.core.StudyPlanSubject;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StudyPlanSubjectMapper {

    @Mapping(target = "studyPlanName", expression = "java(studyPlanLabel(entity.getStudyPlan()))")
    @Mapping(source = "degree.name", target = "degreeName")
    @Mapping(source = "subject.name", target = "subjectName")
    @Mapping(source = "subject.code", target = "subjectCode")
    @Mapping(source = "courseType.name", target = "courseTypeName")
    @Mapping(source = "periodScheme.name", target = "periodSchemeName")
    StudyPlanSubjectResponseDTO toResponseDTO(StudyPlanSubject entity);

    @Mapping(source = "studyPlan.id", target = "studyPlanId")
    @Mapping(source = "degree.id", target = "degreeId")
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "courseType.id", target = "courseTypeId")
    @Mapping(source = "periodScheme.id", target = "periodSchemeId")
    StudyPlanSubjectEditResponseDTO toEditResponseDTO(StudyPlanSubject entity);

    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "subject.name", target = "subjectName")
    @Mapping(source = "degree.id", target = "degreeId")
    @Mapping(source = "degree.name", target = "degreeName")
    StudyPlanSubjectSimpleResponseDTO toSimpleResponseDTO(StudyPlanSubject entity);

    @Mapping(target = "studyPlan", ignore = true)
    @Mapping(target = "degree", ignore = true)
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "courseType", ignore = true)
    @Mapping(target = "periodScheme", ignore = true)
    StudyPlanSubject toEntity(StudyPlanSubjectRequestDTO requestDTO);

    @Mapping(target = "studyPlan", ignore = true)
    @Mapping(target = "degree", ignore = true)
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "courseType", ignore = true)
    @Mapping(target = "periodScheme", ignore = true)
    void updateEntityFromDTO(StudyPlanSubjectRequestDTO requestDTO, @MappingTarget StudyPlanSubject entity);

    // "Básica (2027)"
    default String studyPlanLabel(StudyPlan studyPlan) {
        if (studyPlan == null)
            return null;
        return studyPlan.getName() + " (" + studyPlan.getVersion() + ")";
    }
}
