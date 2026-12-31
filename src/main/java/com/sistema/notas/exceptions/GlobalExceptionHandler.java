package com.sistema.notas.exceptions;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Mensajes por restriccion de BD. La clave es el nombre del indice unico en las migraciones (db/migration).
    private static final Map<String, String> CONSTRAINT_MESSAGES = Map.of(
            "uk_courses_cycle_subject_active", "Ya existe un curso de esta materia en el ciclo indicado.",
            "uk_degrees_tenant_code_active", "Ya existe un grado con este codigo.",
            "uk_sections_tenant_code_active", "Ya existe una seccion con este codigo.",
            "uk_subjects_tenant_code_active", "Ya existe una materia con este codigo.",
            "uk_evaluation_details_eval_student_active", "El estudiante ya tiene una nota registrada en esta evaluacion.",
            "uk_people_tenant_dui_active", "Ya hay una persona registrada con este DUI."
    );

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex){
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                "Recurso no encontrado");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex){
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                "Ocurrio un error Interno"
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handelArgumentNotValidException(MethodArgumentNotValidException ex){
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(
                error -> errors.put(error.getField(), error.getDefaultMessage())
        );
        ErrorResponse errorResponse = new ErrorResponse(
                "Se encontraron errores en los datos enviados", // Un mensaje general
                HttpStatus.BAD_REQUEST.value(),
                "Validacion Fallida",
                errors 
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Red de seguridad: los services validan duplicados antes de guardar, pero si algo se escapa
    // (validacion faltante o dos peticiones simultaneas) la BD lo rechaza y respondemos 409 en vez de 500.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String mensaje = "La operacion entra en conflicto con datos existentes (registro duplicado o relacionado).";

        if (ex.getCause() instanceof ConstraintViolationException cve && cve.getConstraintName() != null) {
            // MySQL puede reportar el nombre como "tabla.restriccion"
            String constraint = cve.getConstraintName().toLowerCase();
            mensaje = CONSTRAINT_MESSAGES.entrySet().stream()
                    .filter(entry -> constraint.endsWith(entry.getKey()))
                    .map(Map.Entry::getValue)
                    .findFirst()
                    .orElse(mensaje);
        }

        ErrorResponse errorResponse = new ErrorResponse(
                mensaje,
                HttpStatus.CONFLICT.value(),
                "Conflicto de integridad de datos"
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
}
