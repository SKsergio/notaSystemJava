package com.sistema.notas.dto.catalogues;

import java.time.LocalDateTime;

public record DegreeEditResponseDTO(
        Integer id,
        String name,
        String code,
        LocalDateTime createdAt,
        Integer educationLevelId
) {}
