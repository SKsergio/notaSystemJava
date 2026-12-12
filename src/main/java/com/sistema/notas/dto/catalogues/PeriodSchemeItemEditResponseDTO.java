package com.sistema.notas.dto.catalogues;

import java.time.LocalDateTime;

public record PeriodSchemeItemEditResponseDTO(
        Integer id,
        String name,
        Double weight,
        Integer sortOrder,
        LocalDateTime createdAt,
        Integer periodSchemeId
) {}
