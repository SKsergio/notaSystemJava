package com.sistema.notas.mapper.catalogues;

import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemEditResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemRequestDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemSimpleResponseDTO;
import com.sistema.notas.entity.catalogues.PeriodSchemeItem;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PeriodSchemeItemMapper {

    @Mapping(source = "periodScheme.name", target = "periodSchemeName")
    PeriodSchemeItemResponseDTO toResponseDTO(PeriodSchemeItem entity);

    @Mapping(source = "periodScheme.id", target = "periodSchemeId")
    PeriodSchemeItemEditResponseDTO toEditResponseDTO(PeriodSchemeItem entity);

    @Mapping(source = "periodScheme.id", target = "periodSchemeId")
    PeriodSchemeItemSimpleResponseDTO toSimpleResponseDTO(PeriodSchemeItem entity);

    @Mapping(target = "periodScheme", ignore = true)
    PeriodSchemeItem toEntity(PeriodSchemeItemRequestDTO requestDTO);

    @Mapping(target = "periodScheme", ignore = true)
    void updateEntityFromDTO(PeriodSchemeItemRequestDTO requestDTO, @MappingTarget PeriodSchemeItem entity);
}
