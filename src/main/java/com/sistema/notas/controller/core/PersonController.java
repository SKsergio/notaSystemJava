package com.sistema.notas.controller.core;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sistema.notas.dto.core.people.PersonSearchResponseDTO;
import com.sistema.notas.service.core.PersonService;

import lombok.RequiredArgsConstructor;

/**
 * Personas del colegio actual. Sirve para encontrar a una persona ya registrada antes de crearle otro perfil
 * (por ejemplo, un docente que tambien es encargado) y enviar su id como personId.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/core/people")
public class PersonController {

    private final PersonService personService;

    // Mismos roles que pueden crear perfiles: ADMIN (docentes, encargados, estudiantes) y TEACHER (estudiantes)
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<List<PersonSearchResponseDTO>> searchPeople(
            @RequestParam(required = false) String dui,
            @RequestParam(required = false) String email) {
        return ResponseEntity.ok(personService.search(dui, email));
    }
}
