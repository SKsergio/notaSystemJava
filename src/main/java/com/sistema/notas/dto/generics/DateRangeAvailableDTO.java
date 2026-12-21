package com.sistema.notas.dto.generics;

import java.time.LocalDate;

public record DateRangeAvailableDTO(
    LocalDate startDate,
    LocalDate endDate
) {
}
