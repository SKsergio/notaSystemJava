-- Cursos sin ciclo academico (CourseType.requireCycle = false), por ejemplo las reposiciones.
-- CourseServiceImpl valida que solo esos tipos de curso queden sin ciclo.
ALTER TABLE courses ALTER COLUMN academic_cycle_id DROP NOT NULL;

-- Etiqueta opcional para distinguir cursos de la misma materia (ej. "Reposicion 1")
ALTER TABLE courses ADD COLUMN label varchar(100);

-- La unicidad materia + ciclo pasa a aplicar solo a los cursos raiz: los derivados (con parent_course_id)
-- pueden repetir la materia. Los cursos sin ciclo no se comparan entre si.
DROP INDEX uk_courses_cycle_subject_active;
CREATE UNIQUE INDEX uk_courses_cycle_subject_active
    ON courses (academic_cycle_id, subject_id) WHERE active AND parent_course_id IS NULL;

-- Cursos de refuerzo/reposicion (CourseType.isReinforcement): porcentaje de su nota que se SUMA a la del curso
-- original (parent_course_id). NULL en los demas cursos.
ALTER TABLE courses ADD COLUMN recovery_percentage double precision;
