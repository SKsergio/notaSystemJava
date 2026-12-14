package com.sistema.notas.dto.catalogues.periodSchema;

import java.time.LocalDateTime;

public record PeriodSchemeItemResponseDTO(
        Integer id,
        String name,
        Double weight,
        Integer sortOrder,
        LocalDateTime createdAt,
        String periodSchemeName
) {}
