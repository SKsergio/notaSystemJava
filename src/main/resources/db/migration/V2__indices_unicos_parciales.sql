-- Reemplaza la columna generada active_key y sus UNIQUE por indices unicos parciales (WHERE active):
-- la unicidad solo aplica entre registros activos, asi un registro borrado no bloquea volver a crearlo.
-- Se conservan los nombres uk_*_active porque GlobalExceptionHandler los usa para elegir el mensaje de error.

-- course_types
ALTER TABLE course_types DROP CONSTRAINT uk_course_types_tenant_code_active;
ALTER TABLE course_types DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_course_types_tenant_code_active
    ON course_types (tenant_id, code) WHERE active;

-- courses
ALTER TABLE courses DROP CONSTRAINT uk_courses_cycle_subject_active;
ALTER TABLE courses DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_courses_cycle_subject_active
    ON courses (academic_cycle_id, subject_id) WHERE active;

-- degrees
ALTER TABLE degrees DROP CONSTRAINT uk_degrees_tenant_code_active;
ALTER TABLE degrees DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_degrees_tenant_code_active
    ON degrees (tenant_id, code) WHERE active;

-- education_levels
ALTER TABLE education_levels DROP CONSTRAINT uk_education_levels_tenant_code_active;
ALTER TABLE education_levels DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_education_levels_tenant_code_active
    ON education_levels (tenant_id, code) WHERE active;

-- evaluation_details
ALTER TABLE evaluation_details DROP CONSTRAINT uk_evaluation_details_eval_student_active;
ALTER TABLE evaluation_details DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_evaluation_details_eval_student_active
    ON evaluation_details (evaluation_id, student_id) WHERE active;

-- managers
ALTER TABLE managers DROP CONSTRAINT uk_managers_person_active;
ALTER TABLE managers DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_managers_person_active
    ON managers (person_id) WHERE active;

-- people
ALTER TABLE people DROP CONSTRAINT uk_people_tenant_dui_active;
ALTER TABLE people DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_people_tenant_dui_active
    ON people (tenant_id, dui) WHERE active;

-- period_scheme_items
ALTER TABLE period_scheme_items DROP CONSTRAINT uk_period_scheme_items_scheme_name_active;
ALTER TABLE period_scheme_items DROP CONSTRAINT uk_period_scheme_items_scheme_order_active;
ALTER TABLE period_scheme_items DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_period_scheme_items_scheme_name_active
    ON period_scheme_items (period_scheme_id, name) WHERE active;
CREATE UNIQUE INDEX uk_period_scheme_items_scheme_order_active
    ON period_scheme_items (period_scheme_id, sort_order) WHERE active;

-- period_schemes
ALTER TABLE period_schemes DROP CONSTRAINT uk_period_schemes_tenant_code_active;
ALTER TABLE period_schemes DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_period_schemes_tenant_code_active
    ON period_schemes (tenant_id, code) WHERE active;

-- sections
ALTER TABLE sections DROP CONSTRAINT uk_sections_tenant_code_active;
ALTER TABLE sections DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_sections_tenant_code_active
    ON sections (tenant_id, code) WHERE active;

-- students
ALTER TABLE students DROP CONSTRAINT uk_students_person_active;
ALTER TABLE students DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_students_person_active
    ON students (person_id) WHERE active;

-- study_plan_subjects
ALTER TABLE study_plan_subjects DROP CONSTRAINT uk_study_plan_subjects_plan_degree_subject_active;
ALTER TABLE study_plan_subjects DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_study_plan_subjects_plan_degree_subject_active
    ON study_plan_subjects (tenant_id, study_plan_id, degree_id, subject_id) WHERE active;

-- study_plans
ALTER TABLE study_plans DROP CONSTRAINT uk_study_plans_tenant_name_version_active;
ALTER TABLE study_plans DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_study_plans_tenant_name_version_active
    ON study_plans (tenant_id, name, version) WHERE active;

-- subjects
ALTER TABLE subjects DROP CONSTRAINT uk_subjects_tenant_code_active;
ALTER TABLE subjects DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_subjects_tenant_code_active
    ON subjects (tenant_id, code) WHERE active;

-- teachers
ALTER TABLE teachers DROP CONSTRAINT uk_teachers_person_active;
ALTER TABLE teachers DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_teachers_person_active
    ON teachers (person_id) WHERE active;

-- user_tenant_access
ALTER TABLE user_tenant_access DROP CONSTRAINT uk_user_tenant_access_user_tenant_role_active;
ALTER TABLE user_tenant_access DROP COLUMN active_key;
CREATE UNIQUE INDEX uk_user_tenant_access_user_tenant_role_active
    ON user_tenant_access (user_id, tenant_id, role_id) WHERE active;
