package com.sistema.notas.service.core.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistema.notas.dto.core.academicCycle.GenerateStructureRequestDTO;
import com.sistema.notas.dto.core.academicCycle.GenerateStructureResponseDTO;
import com.sistema.notas.dto.core.academicCycle.GenerateStructureResponseDTO.SubjectResult;
import com.sistema.notas.dto.core.academicCycle.SubjectTeacherDTO;
import com.sistema.notas.entity.catalogues.Period;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.entity.catalogues.PeriodSchemeItem;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.StudyPlanSubject;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.entity.enums.StatusEnum;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.catalogues.PeriodSchemeItemRepository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.respository.core.TeacherRepository;
import com.sistema.notas.service.core.AcademicStructureService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AcademicStructureServiceImpl implements AcademicStructureService {

    private final AcademicCycleRepository academicCycleRepository;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;
    private final TeacherRepository teacherRepository;
    private final CoursesRespository coursesRespository;
    private final PeriodRespository periodRespository;
    private final PeriodSchemeItemRepository periodSchemeItemRepository;

    /**
     * Genera la estructura del ciclo a partir de su plan de estudios:
     * un curso por cada materia del plan para el grado del ciclo y, en cada curso, los periodos de su esquema.
     * Las materias que ya tienen curso en el ciclo se omiten, asi que se puede volver a ejecutar
     * despues de agregar materias al plan. Todo ocurre en una transaccion.
     */
    @Override
    @Transactional
    public GenerateStructureResponseDTO generateForCycle(Integer academicCycleId, GenerateStructureRequestDTO request) {
        AcademicCycle academicCycle = academicCycleRepository.findById(academicCycleId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un ciclo con ID: " + academicCycleId));

        if (academicCycle.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede generar la estructura de un ciclo cerrado.");
        }

        StudyPlan studyPlan = academicCycle.getStudyPlan();
        if (studyPlan == null) {
            throw new BadRequestException("El ciclo no tiene un plan de estudios asignado.");
        }

        List<StudyPlanSubject> planSubjects = studyPlanSubjectRepository.findByStudyPlanIdAndDegreeId(
                studyPlan.getId(), academicCycle.getDegree().getId(), Sort.by("sortOrder"));
        if (planSubjects.isEmpty()) {
            throw new BadRequestException("El plan de estudios no tiene materias registradas para el grado del ciclo.");
        }

        Map<Integer, Teacher> teacherBySubject = resolveTeachers(request, planSubjects);

        Map<Integer, List<PeriodSchemeItem>> itemsByScheme = new HashMap<>();
        List<SubjectResult> created = new ArrayList<>();
        List<SubjectResult> skipped = new ArrayList<>();
        int periodsCreated = 0;

        for (StudyPlanSubject planSubject : planSubjects) {
            String subjectName = planSubject.getSubject().getName();

            if (coursesRespository.isCourseDuplicated(planSubject.getSubject().getId(), academicCycle.getId())) {
                skipped.add(new SubjectResult(planSubject.getId(), subjectName, null,
                        "Ya existe un curso de esta materia en el ciclo."));
                continue;
            }

            Course course = buildCourse(planSubject, academicCycle,
                    teacherBySubject.getOrDefault(planSubject.getId(), academicCycle.getTutor()));
            coursesRespository.save(course);

            PeriodScheme scheme = resolveScheme(planSubject, studyPlan);
            List<PeriodSchemeItem> items = scheme == null ? List.of()
                    : itemsByScheme.computeIfAbsent(scheme.getId(),
                            periodSchemeItemRepository::findByPeriodSchemeIdOrderBySortOrderAsc);

            String detail;
            if (items.isEmpty()) {
                detail = "Curso creado sin periodos: el esquema de periodos no tiene ítems.";
            } else {
                List<Period> periods = buildPeriods(course, items, academicCycle.getStartDate(), academicCycle.getEndDate());
                if (periods.isEmpty()) {
                    detail = "Curso creado sin periodos: el ciclo dura menos días que los periodos del esquema.";
                } else {
                    periodRespository.saveAll(periods);
                    periodsCreated += periods.size();
                    detail = periods.size() + " periodos creados (" + scheme.getName() + ")";
                }
            }

            created.add(new SubjectResult(planSubject.getId(), subjectName, course.getId(), detail));
        }

        return new GenerateStructureResponseDTO(created.size(), periodsCreated, created, skipped);
    }

    // studyPlanSubjectId -> docente; valida que las materias sean del plan del ciclo y que los docentes existan
    private Map<Integer, Teacher> resolveTeachers(GenerateStructureRequestDTO request, List<StudyPlanSubject> planSubjects) {
        if (request == null || request.teachers() == null || request.teachers().isEmpty()) {
            return Map.of();
        }

        Set<Integer> planSubjectIds = planSubjects.stream().map(StudyPlanSubject::getId).collect(Collectors.toSet());
        Map<Integer, Integer> teacherIdBySubject = new HashMap<>();
        for (SubjectTeacherDTO item : request.teachers()) {
            if (!planSubjectIds.contains(item.studyPlanSubjectId())) {
                throw new BadRequestException("La materia del plan con ID " + item.studyPlanSubjectId()
                        + " no pertenece al plan de estudios y grado del ciclo.");
            }
            if (teacherIdBySubject.put(item.studyPlanSubjectId(), item.teacherId()) != null) {
                throw new BadRequestException("La materia del plan con ID " + item.studyPlanSubjectId()
                        + " viene repetida en la lista de docentes.");
            }
        }

        Map<Integer, Teacher> teachers = teacherRepository.findAllById(Set.copyOf(teacherIdBySubject.values())).stream()
                .collect(Collectors.toMap(Teacher::getId, Function.identity()));

        Map<Integer, Teacher> result = new HashMap<>();
        teacherIdBySubject.forEach((planSubjectId, teacherId) -> {
            Teacher teacher = teachers.get(teacherId);
            if (teacher == null) {
                throw new ResourceNotFoundException("No existe el docente con ID: " + teacherId);
            }
            result.put(planSubjectId, teacher);
        });
        return result;
    }

    // Las fechas quedan en null: el curso hereda las del ciclo
    private Course buildCourse(StudyPlanSubject planSubject, AcademicCycle academicCycle, Teacher teacher) {
        Course course = new Course();
        course.setAcademicCycle(academicCycle);
        course.setSubject(planSubject.getSubject());
        course.setStudyPlanSubject(planSubject);
        course.setCourseType(planSubject.getCourseType());
        course.setTeacher(teacher);
        course.setValorityUnity(planSubject.getCreditUnits() != null ? planSubject.getCreditUnits().doubleValue() : 0.0);
        course.setEvaluationMode(planSubject.getCourseType().getDefaultEvaluationMode());
        course.setAbility(academicCycle.getAbility());
        return course;
    }

    // Prioridad: esquema de la materia del plan -> del plan de estudios -> del nivel educativo
    private PeriodScheme resolveScheme(StudyPlanSubject planSubject, StudyPlan studyPlan) {
        if (planSubject.getPeriodScheme() != null) {
            return planSubject.getPeriodScheme();
        }
        if (studyPlan.getPeriodScheme() != null) {
            return studyPlan.getPeriodScheme();
        }
        return studyPlan.getEducationLevel() != null ? studyPlan.getEducationLevel().getPeriodScheme() : null;
    }

    // Divide [start, end] en tramos iguales y consecutivos, uno por item del esquema (en su orden)
    private List<Period> buildPeriods(Course course, List<PeriodSchemeItem> items, LocalDate start, LocalDate end) {
        int n = items.size();
        long totalDays = ChronoUnit.DAYS.between(start, end) + 1;
        if (totalDays < n) {
            return List.of();
        }

        List<Period> periods = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            PeriodSchemeItem item = items.get(i);
            Period period = new Period();
            period.setName(item.getName());
            period.setWeight(item.getWeight());
            period.setStartDate(start.plusDays(i * totalDays / n));
            period.setEndDate(start.plusDays((i + 1) * totalDays / n - 1));
            period.setCourse(course);
            periods.add(period);
        }
        return periods;
    }
}
