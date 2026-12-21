package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.CourseType.CourseTypeRequestDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeResponseDTO;
import com.sistema.notas.entity.catalogues.CourseType;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CourseTypeMapper {

    CourseTypeResponseDTO toResponseDTO(CourseType entity);

    CourseType toEntity(CourseTypeRequestDTO requestDTO);

    void updateEntityFromDTO(CourseTypeRequestDTO requestDTO, @MappingTarget CourseType entity);
}
