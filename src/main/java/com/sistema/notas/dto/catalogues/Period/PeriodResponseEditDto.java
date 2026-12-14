package com.sistema.notas.dto.catalogues.Period;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.sistema.notas.entity.enums.StatusEnum;

public record PeriodResponseEditDto(
     Integer id,
        String name,
        LocalDateTime createdAt,
        StatusEnum status,
        LocalDate startDate,
        LocalDate endDate,
        Double weight,
        Integer courseId
) {
    
}
