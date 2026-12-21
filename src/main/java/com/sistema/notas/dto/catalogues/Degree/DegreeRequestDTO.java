package com.sistema.notas.dto.catalogues.Degree;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DegreeRequestDTO(
        @NotBlank(message = "El nombre es obligatorio y no puede venir vacio")
        @Size(max = 100, message = "El nombre no puede tener mas de 100 caracteres")
        String name,

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 25, message = "El codigo no puede tener mas de 25 caracteres")
        String code,

        @NotNull(message = "El nivel educativo es obligatorio.")
        @Positive(message = "El ID del nivel educativo debe ser un número positivo válido.")
        Integer educationLevelId
) {
    public DegreeRequestDTO {
        if (name != null) name = name.trim().toUpperCase();
        if (code != null) code = code.trim().toUpperCase();
    }
}
