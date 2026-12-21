package com.sistema.notas.dto.catalogues.Period;
import com.sistema.notas.entity.enums.StatusEnum;

import java.time.LocalDateTime;
import java.time.LocalDate;

public record PeriodResponseDTO(
        Integer id,
        String name,
        LocalDateTime createdAt,
        StatusEnum status,
        LocalDate startDate,
        LocalDate endDate,
        Double weight,
        String courseName
) {}