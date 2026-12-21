package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.Degree.DegreeEditResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeRequestDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeResponseDTO;
import com.sistema.notas.entity.catalogues.Degree;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DegreeMapper {

    @Mapping(source = "educationLevel.name", target = "educationLevelName")
    DegreeResponseDTO toResponseDTO(Degree entity);

    @Mapping(source = "educationLevel.id", target = "educationLevelId")
    DegreeEditResponseDTO toEditResponseDTO(Degree entity);

    @Mapping(target = "educationLevel", ignore = true)
    Degree toEntity(DegreeRequestDTO requestDTO);

    @Mapping(target = "educationLevel", ignore = true)
    void updateEntityFromDTO(DegreeRequestDTO requestDTO, @MappingTarget Degree entity);
}
