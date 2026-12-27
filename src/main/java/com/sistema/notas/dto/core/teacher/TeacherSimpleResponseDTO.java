package com.sistema.notas.dto.core.teacher;

public record TeacherSimpleResponseDTO(
        Integer id,
        Integer personId,
        String fullName,
        String email,
        String routePhoto,
        int age,
        String dui
       ) {
}
