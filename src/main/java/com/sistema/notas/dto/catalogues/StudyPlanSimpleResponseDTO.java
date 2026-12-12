package com.sistema.notas.dto.catalogues;

public record StudyPlanSimpleResponseDTO(
        Integer id,
        String name,
        String version,
        Integer educationLevelId
) {}
