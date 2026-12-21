package com.sistema.notas.dto.catalogues.periodSchema;

import java.time.LocalDateTime;

public record PeriodSchemeItemEditResponseDTO(
        Integer id,
        String name,
        Double weight,
        Integer sortOrder,
        LocalDateTime createdAt,
        Integer periodSchemeId
) {}
