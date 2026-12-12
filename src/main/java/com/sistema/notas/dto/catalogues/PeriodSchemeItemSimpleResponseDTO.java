package com.sistema.notas.dto.catalogues;

public record PeriodSchemeItemSimpleResponseDTO(
        Integer id,
        String name,
        Double weight,
        Integer sortOrder,
        Integer periodSchemeId
) {}
