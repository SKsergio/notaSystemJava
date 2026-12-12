package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.EducationLevelEditResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevelRequestDTO;
import com.sistema.notas.dto.catalogues.EducationLevelResponseDTO;
import com.sistema.notas.entity.catalogues.EducationLevel;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EducationLevelMapper {

    @Mapping(source = "periodScheme.name", target = "periodSchemeName")
    EducationLevelResponseDTO toResponseDTO(EducationLevel entity);

    @Mapping(source = "periodScheme.id", target = "periodSchemeId")
    EducationLevelEditResponseDTO toEditResponseDTO(EducationLevel entity);

    @Mapping(target = "periodScheme", ignore = true)
    EducationLevel toEntity(EducationLevelRequestDTO requestDTO);

    @Mapping(target = "periodScheme", ignore = true)
    void updateEntityFromDTO(EducationLevelRequestDTO requestDTO, @MappingTarget EducationLevel entity);
}
