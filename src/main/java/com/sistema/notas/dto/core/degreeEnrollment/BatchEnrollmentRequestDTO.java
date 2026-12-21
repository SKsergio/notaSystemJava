package com.sistema.notas.dto.core.degreeEnrollment;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BatchEnrollmentRequestDTO(
    @NotNull Integer academicCycleId,
    @NotEmpty List<Integer> studentIds
) {}