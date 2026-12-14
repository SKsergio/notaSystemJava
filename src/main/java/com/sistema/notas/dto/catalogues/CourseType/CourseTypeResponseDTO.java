package com.sistema.notas.dto.catalogues.CourseType;

import java.time.LocalDateTime;

public record CourseTypeResponseDTO(
        Integer id,
        String name,
        String code,
        LocalDateTime createdAt,
        Boolean requireCycle,
        Boolean isReinforcement,
        String defaultEvaluationMode,
        Boolean issuesCertificate
) {}
