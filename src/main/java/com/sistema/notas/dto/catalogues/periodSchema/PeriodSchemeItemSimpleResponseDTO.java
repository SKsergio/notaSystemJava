package com.sistema.notas.dto.catalogues.periodSchema;

public record PeriodSchemeItemSimpleResponseDTO(
        Integer id,
        String name,
        Double weight,
        Integer sortOrder,
        Integer periodSchemeId
) {}
