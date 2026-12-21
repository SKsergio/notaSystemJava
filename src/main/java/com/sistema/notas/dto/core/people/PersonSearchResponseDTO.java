package com.sistema.notas.dto.core.people;

import java.time.LocalDate;

import com.sistema.notas.entity.enums.GenderEnum;

/**
 * Persona ya registrada en el colegio, con los perfiles que tiene. Un id de perfil en null significa que la persona
 * no tiene ese perfil todavia: para agregarselo, se envia este id como personId al crear el perfil.
 * Trae los datos personales por separado para que el frontend prellene el formulario del nuevo perfil.
 */
public record PersonSearchResponseDTO(
        Integer id,
        String fullName,
        String firstName,
        String secondName,
        String firstLastName,
        String secondLastName,
        String dui,
        String email,
        String phoneNumber,
        String address,
        GenderEnum gender,
        LocalDate birthDate,
        String routePhoto,
        Integer teacherId,
        Integer managerId,
        Integer studentId
) {
}
