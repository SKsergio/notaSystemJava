package com.sistema.notas.dto.core.people;

import java.time.LocalDate;

import org.springframework.web.multipart.MultipartFile;

import com.sistema.notas.entity.enums.GenderEnum;

/**
 * Datos personales que traen los DTOs de alta y edicion de perfiles (docente, encargado, estudiante).
 * Los records los implementan solo con declarar componentes con estos nombres.
 */
public interface PersonDataDTO {
    String firstName();

    String secondName();

    String firstLastName();

    String secondLastName();

    String address();

    String phoneNumber();

    String email();

    GenderEnum gender();

    LocalDate birthDate();

    MultipartFile photo();

    // Los estudiantes no registran DUI
    default String dui() {
        return null;
    }
}
