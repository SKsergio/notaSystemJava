package com.sistema.notas.dto.core.student;

import com.sistema.notas.entity.enums.GenderEnum;

import java.time.LocalDate;

public record StudentFullResponseDTO(
        Integer id,
        Integer personId,
        String fullName,
        String carnet,
        String email,
        int age,
        String routePhoto,
        GenderEnum gender,
        String address,
        String phoneNumber,
        LocalDate birthDate,
        String currentDegree,
        Integer academicCycleId
        // ciclo académico actual
        // cum global(calculado en base a sus calificaciones)
        // historial de cursos con sus calificaciones
        // historial de grades con sus detalles
) {
}
