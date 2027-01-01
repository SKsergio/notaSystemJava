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

        // Mensajes por restriccion de BD. La clave es el nombre del indice unico en las
        // migraciones (db/migration).
        private static final Map<String, String> CONSTRAINT_MESSAGES = Map.ofEntries(
                        Map.entry("uk_academic_cycles_degree_section_start_active",
                                        "Ya existe un ciclo academico para este grado y seccion con esa fecha de inicio."),
                        Map.entry("uk_course_registration_course_student_active",
                                        "El estudiante ya esta inscrito en este curso."),
                        Map.entry("uk_course_types_tenant_code_active", "Ya existe un tipo de curso con este codigo."),
                        Map.entry("uk_courses_cycle_subject_active",
                                        "Ya existe un curso de esta materia en el ciclo indicado."),
                        Map.entry("uk_degree_enrollment_cycle_student_active",
                                        "El estudiante ya esta matriculado en este ciclo."),
                        Map.entry("uk_degrees_tenant_code_active", "Ya existe un grado con este codigo."),
                        Map.entry("uk_education_levels_tenant_code_active",
                                        "Ya existe un nivel educativo con este codigo."),
                        Map.entry("uk_evaluation_details_eval_student_active",
                                        "El estudiante ya tiene una nota registrada en esta evaluacion."),
                        Map.entry("uk_evaluations_period_name_active",
                                        "Ya existe una evaluacion con este nombre en el periodo."),
                        Map.entry("uk_manager_students_manager_student_active",
                                        "Este encargado ya esta asignado al estudiante."),
                        Map.entry("uk_managers_person_active", "Esta persona ya tiene un perfil de encargado."),
                        Map.entry("uk_people_tenant_dui_active", "Ya hay una persona registrada con este DUI."),
                        Map.entry("uk_period_scheme_items_scheme_name_active",
                                        "Ya existe un periodo con este nombre en el esquema."),
                        Map.entry("uk_period_scheme_items_scheme_order_active",
                                        "Ya existe un periodo con este orden en el esquema."),
                        Map.entry("uk_period_schemes_tenant_code_active",
                                        "Ya existe un esquema de periodos con este codigo."),
                        Map.entry("uk_periods_course_name_active", "Ya existe un periodo con este nombre en el curso."),
                        Map.entry("uk_sections_tenant_code_active", "Ya existe una seccion con este codigo."),
                        Map.entry("uk_students_person_active", "Esta persona ya tiene un perfil de estudiante."),
                        Map.entry("uk_study_plan_subjects_plan_degree_subject_active",
                                        "Esta materia ya forma parte del plan de estudios para el grado indicado."),
                        Map.entry("uk_study_plans_tenant_name_version_active",
                                        "Ya existe un plan de estudios con este nombre y version."),
                        Map.entry("uk_subjects_tenant_code_active", "Ya existe una materia con este codigo."),
                        Map.entry("uk_teachers_person_active", "Esta persona ya tiene un perfil de docente."),
                        Map.entry("uk_user_tenant_access_user_tenant_role_active",
                                        "El usuario ya tiene este rol en el colegio."));

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
                ErrorResponse errorResponse = new ErrorResponse(
                                ex.getMessage(),
                                HttpStatus.NOT_FOUND.value(),
                                "Recurso no encontrado");
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex) {
                ErrorResponse errorResponse = new ErrorResponse(
                                ex.getMessage(),
                                HttpStatus.BAD_REQUEST.value(),
                                "Ocurrio un error Interno");
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handelArgumentNotValidException(MethodArgumentNotValidException ex) {

                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getFieldErrors().forEach(
                                error -> errors.put(error.getField(), error.getDefaultMessage()));
                ErrorResponse errorResponse = new ErrorResponse(
                                "Se encontraron errores en los datos enviados", // Un mensaje general
                                HttpStatus.BAD_REQUEST.value(),
                                "Validacion Fallida",
                                errors);

                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
                String mensaje = "La operacion entra en conflicto con datos existentes (registro duplicado o relacionado).";

                if (ex.getCause() instanceof ConstraintViolationException cve && cve.getConstraintName() != null) {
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
                                "Conflicto de integridad de datos");
                return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
}
