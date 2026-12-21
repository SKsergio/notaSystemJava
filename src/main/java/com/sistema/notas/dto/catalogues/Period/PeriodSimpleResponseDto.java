package com.sistema.notas.dto.catalogues.Period;

import java.time.LocalDate;

public record PeriodSimpleResponseDto(Integer id, String name, LocalDate startDate, LocalDate endDate, Integer courseId) {
}
