package com.sistema.notas.dto.catalogues.Period;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GeneratePeriodsRequestDTO(
        @NotNull(message = "El ciclo es obligatorio.")
        @Positive(message = "El ID del ciclo debe ser un número positivo válido.")
        Integer academicCycleId,

        @NotEmpty(message = "Debe enviar al menos un periodo en la plantilla.")
        List<@Valid PeriodTemplateItemDTO> periods
) {
}
