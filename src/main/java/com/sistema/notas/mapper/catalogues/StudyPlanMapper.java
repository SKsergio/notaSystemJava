package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanEditResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanRequestDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.entity.catalogues.StudyPlan;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StudyPlanMapper {

    @Mapping(source = "educationLevel.name", target = "educationLevelName")
    @Mapping(source = "periodScheme.name", target = "periodSchemeName")
    StudyPlanResponseDTO toResponseDTO(StudyPlan entity);

    @Mapping(source = "educationLevel.id", target = "educationLevelId")
    @Mapping(source = "periodScheme.id", target = "periodSchemeId")
    StudyPlanEditResponseDTO toEditResponseDTO(StudyPlan entity);

    @Mapping(source = "educationLevel.id", target = "educationLevelId")
    StudyPlanSimpleResponseDTO toSimpleResponseDTO(StudyPlan entity);

    @Mapping(target = "educationLevel", ignore = true)
    @Mapping(target = "periodScheme", ignore = true)
    StudyPlan toEntity(StudyPlanRequestDTO requestDTO);

    @Mapping(target = "educationLevel", ignore = true)
    @Mapping(target = "periodScheme", ignore = true)
    void updateEntityFromDTO(StudyPlanRequestDTO requestDTO, @MappingTarget StudyPlan entity);
}
