package com.sistema.notas.dto.catalogues.Degree;

import java.time.LocalDateTime;

public record DegreeResponseDTO(
        Integer id,
        String name,
        String code,
        LocalDateTime createdAt,
        String educationLevelName
) {}
