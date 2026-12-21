package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.Period.PeriodRequestDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseEditDto;
import com.sistema.notas.entity.catalogues.Period;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PeriodMapper {
    @Mapping(source = "course.name", target = "courseName")
    PeriodResponseDTO toResponseDTO(Period period);

    @Mapping(target = "course", ignore = true)
    Period toEntity(PeriodRequestDTO requestDTO);

    @Mapping(source = "course.id", target = "courseId")
    PeriodResponseEditDto toEditResponseDTO(Period entity);

    Period updateEntityFromDTO(PeriodRequestDTO requestDTO, @MappingTarget Period period);
}
