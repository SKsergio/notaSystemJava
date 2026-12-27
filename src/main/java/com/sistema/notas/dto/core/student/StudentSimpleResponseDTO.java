package com.sistema.notas.dto.core.student;

public record StudentSimpleResponseDTO(
        Integer id,
        Integer personId,
        String fullName,
        String carnet,
        String email,
        String routePhoto,
        int age
    ) {
}
