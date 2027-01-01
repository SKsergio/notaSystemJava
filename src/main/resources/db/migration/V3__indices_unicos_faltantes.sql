-- Indices unicos parciales que faltaban. Respaldan en la BD reglas que los servicios ya validan, para que dos
-- peticiones simultaneas no puedan crear duplicados. Solo aplican entre registros activos (ver V2).
-- Al agregar un indice uk_*_active, agregar su mensaje en GlobalExceptionHandler.CONSTRAINT_MESSAGES.

-- Un estudiante se matricula una sola vez en cada ciclo
CREATE UNIQUE INDEX uk_degree_enrollment_cycle_student_active
    ON degree_enrollment (academic_cycle_id, student_id) WHERE active;

-- Un estudiante se inscribe una sola vez en cada curso
CREATE UNIQUE INDEX uk_course_registration_course_student_active
    ON course_registration (course_id, student_id) WHERE active;

-- Un encargado se asigna una sola vez a cada estudiante
CREATE UNIQUE INDEX uk_manager_students_manager_student_active
    ON manager_students (manager_id, student_id) WHERE active;

-- El nombre del periodo no se repite dentro del curso (sin distinguir mayusculas, igual que PeriodServiceImpl)
CREATE UNIQUE INDEX uk_periods_course_name_active
    ON periods (course_id, lower(name)) WHERE active;

-- El nombre de la evaluacion no se repite dentro del periodo (sin distinguir mayusculas)
CREATE UNIQUE INDEX uk_evaluations_period_name_active
    ON evaluations (period_id, lower(name)) WHERE active;

-- Evita registrar dos veces el mismo ciclo. El traslape parcial de fechas lo valida AcademicCycleServiceImpl:
-- un indice unico no puede comparar rangos.
CREATE UNIQUE INDEX uk_academic_cycles_degree_section_start_active
    ON academic_cycles (degree_id, section_id, start_date) WHERE active;
