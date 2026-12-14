package com.sistema.notas.dto.catalogues.Period;

import java.time.LocalDate;

import com.sistema.notas.entity.enums.StatusEnum;

public record PeriodByCycleSubjectResponseDTO(
        Integer id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Double weight,
        StatusEnum status,
        Integer courseId
) {
}
