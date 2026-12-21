package com.sistema.notas.dto.catalogues.StudyPlan;

public record StudyPlanSimpleResponseDTO(
        Integer id,
        String name,
        String version,
        Integer educationLevelId
) {}
