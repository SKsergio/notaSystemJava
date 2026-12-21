package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.dto.core.course.*;
import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.entity.enums.StatusEnum;
import com.sistema.notas.respository.core.EvaluationsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.entity.catalogues.Subject;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.StudyPlanSubject;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.CourseMapper;
import com.sistema.notas.respository.catalogues.CourseTypeRepository;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.catalogues.SubjectRepository;
import com.sistema.notas.respository.core.CourseRegistrationRepository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.respository.core.TeacherRepository;
import com.sistema.notas.service.core.CourseService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.course.CourseSpecification;
import com.sistema.notas.utils.AcademicClosureValidator;
import com.sistema.notas.utils.DateRangeValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    // tools para todo el proceso
    private final CoursesRespository coursesRespository;
    private final CourseMapper courseMapper;
    private final PageMapper pageMapper;

    // relaciones
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final AcademicCycleRepository academicCycleRepository;
    private final CourseRegistrationRepository courseRegistrationRepository;
    private final CourseTypeRepository courseTypeRepository;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;
    // cerrar en cascada
    private final PeriodRespository periodRespository;
    private final EvaluationsRepository evaluationsRepository;
    private final AcademicClosureValidator academicClosureValidator;

    @Override
    public CourseResponseDTO save(CourseRequestDTO courseDto) {
        if (coursesRespository.isCourseDuplicated(courseDto.subjectId(), courseDto.academicCycleId())) {
            throw new BadRequestException("Ya existe un curso con los detalles especificados");
        }

        // validaciones
        Teacher teacher = teacherRepository.findById(courseDto.teacherId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + courseDto.teacherId()));

        Subject subject = subjectRepository.findById(courseDto.subjectId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe una materia con ID: " + courseDto.subjectId()));

        AcademicCycle academicCycle = academicCycleRepository.findById(courseDto.academicCycleId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No existe una detalle grado con ID: " + courseDto.academicCycleId()));

        if (academicCycle.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se pueden crear cursos en un ciclo cerrado.");
        }

        validateDatesWithinGrade(courseDto, academicCycle);

        Course entity = courseMapper.toEntity(courseDto);

        entity.setSubject(subject);
        entity.setTeacher(teacher);
        entity.setAcademicCycle(academicCycle);
        applyExtraRelations(courseDto, entity, academicCycle, null);

        Course saved = coursesRespository.save(entity);
        return courseMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public CourseResponseDTO update(Integer id, CourseRequestDTO courseDto) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con el id: " + id));

        // Un curso no se mueve de ciclo: sus inscripciones, periodos y notas pertenecen a ese ciclo
        if (!courseFind.getAcademicCycle().getId().equals(courseDto.academicCycleId())) {
            throw new BadRequestException("No se puede cambiar el ciclo de un curso. Elimínelo y créelo en el ciclo correcto.");
        }

        if (courseFind.getAcademicCycle().getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede editar el curso porque su ciclo está cerrado.");
        }

        if (courseFind.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede editar un curso cerrado. Reábralo primero.");
        }

        // Cambiar la materia cambia que se esta evaluando: solo antes de definir periodos
        if (!courseFind.getSubject().getId().equals(courseDto.subjectId()) && periodRespository.existsByCourseId(id)) {
            throw new BadRequestException("No se puede cambiar la materia de un curso que ya tiene periodos.");
        }

        if (coursesRespository.isCourseDuplicatedForUpdate(courseDto.subjectId(), courseDto.academicCycleId(),id)) {
            throw new BadRequestException("Ya existe un curso con estos datos.");
        }

        // validaciones
        Teacher teacher = teacherRepository.findById(courseDto.teacherId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + courseDto.teacherId()));

        Subject subject = subjectRepository.findById(courseDto.subjectId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe una materia con ID: " + courseDto.subjectId()));

        AcademicCycle academicCycle = courseFind.getAcademicCycle();

        LocalDate[] range = validateDatesWithinGrade(courseDto, academicCycle);

        DateRangeValidator.requireNoChildrenOutside(
                periodRespository.countOutsideRangeByCourse(id, range[0], range[1]),
                "periodos", range[0], range[1]);

        courseFind.setSubject(subject);
        courseFind.setTeacher(teacher);
        applyExtraRelations(courseDto, courseFind, academicCycle, id);

        courseMapper.updateEntityFromDTO(courseDto, courseFind);
        return courseMapper.toResponseDTO(courseFind);
    }

   
    private void applyExtraRelations(CourseRequestDTO courseDto, Course course, AcademicCycle academicCycle, Integer courseId) {
        CourseType courseType = courseTypeRepository.findById(courseDto.courseTypeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un tipo de curso con ID: " + courseDto.courseTypeId()));
        course.setCourseType(courseType);

        StudyPlanSubject studyPlanSubject = null;
        if (courseDto.studyPlanSubjectId() != null) {
            studyPlanSubject = studyPlanSubjectRepository.findById(courseDto.studyPlanSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No existe una materia de plan de estudios con ID: " + courseDto.studyPlanSubjectId()));

            if (!studyPlanSubject.getSubject().getId().equals(courseDto.subjectId())) {
                throw new BadRequestException("La materia del plan de estudios no corresponde a la materia del curso.");
            }

            if (academicCycle.getDegree() != null
                    && !studyPlanSubject.getDegree().getId().equals(academicCycle.getDegree().getId())) {
                throw new BadRequestException("La materia del plan de estudios no corresponde al grado del ciclo académico.");
            }
        }
        course.setStudyPlanSubject(studyPlanSubject);

        Course parent = null;
        if (courseDto.parentId() != null) {
            if (courseDto.parentId().equals(courseId)) {
                throw new BadRequestException("Un curso no puede ser su propio curso padre.");
            }

            parent = coursesRespository.findById(courseDto.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No existe el curso padre con ID: " + courseDto.parentId()));

            // evitar ciclos: el curso no puede ser ancestro de su nuevo padre
            if (courseId != null) {
                for (Course ancestor = parent.getParentCourse(); ancestor != null; ancestor = ancestor.getParentCourse()) {
                    if (courseId.equals(ancestor.getId())) {
                        throw new BadRequestException("El curso padre seleccionado depende de este curso.");
                    }
                }
            }
        }
        course.setParentCourse(parent);
    }

    private LocalDate[] validateDatesWithinGrade(CourseRequestDTO courseDto, AcademicCycle academicCycle) {
        LocalDate start = courseDto.startDate() != null ? courseDto.startDate() : academicCycle.getStartDate();
        LocalDate end = courseDto.endDate() != null ? courseDto.endDate() : academicCycle.getEndDate();

        DateRangeValidator.requireWithin(start, end,
                academicCycle.getStartDate(), academicCycle.getEndDate(),
                "el curso", "el grado");

        return new LocalDate[]{start, end};
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con esta id"));

        if (courseFind.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede eliminar un curso cerrado.");
        }

        // Igual que periodos y evaluaciones: no se borra un padre con hijos activos
        if (periodRespository.existsByCourseId(id)) {
            throw new BadRequestException("No se puede eliminar el curso porque tiene periodos registrados. Elimínelos primero.");
        }

        if (courseRegistrationRepository.existsByCourseId(id)) {
            throw new BadRequestException("No se puede eliminar el curso porque tiene estudiantes inscritos. Retírelos primero.");
        }

        if (coursesRespository.existsByParentCourseId(id)) {
            throw new BadRequestException("No se puede eliminar el curso porque otros cursos dependen de él.");
        }

        coursesRespository.delete(courseFind);
    }

    @Override
    public PaginateResponse<CourseResponseDTO> obtenerCoursePaginados(int page, int size, String search,
                                                                      LocalDate fromDate, LocalDate toDate) {
        Pageable pagable = DefaultSort.page(page, size);

        Specification<Course> filtros = Specification
                .where(CourseSpecification.search(search))
                .and(CatalogoSpecification.<Course>createdBetween(fromDate, toDate));

        Page<Course> courses = coursesRespository.findAll(filtros, pagable);

        return pageMapper.toPaginateResponse(
                courses,
                courseMapper::toResponseDTO);
    }

    @Override
    public List<CourseSimpleResponseDTO> listarToSelects() {
        List<Course> courses = coursesRespository.findAll(DefaultSort.CREATION_ASC);

        return courses.stream()
                .map(co -> new CourseSimpleResponseDTO(
                        co.getId(),
                        co.getName(),
                        co.getAcademicCycle().getId(),
                        co.getCode(), co.getStatus(), co.getTotalStudents(),
                        co.getAcademicCycle().getYear()))
                .toList();
    }

    @Override
    public CourseFullResponseDTO obtenerOneCourse(Integer id) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con el id: " + id));

        Integer totalStudents = courseRegistrationRepository.countByCourseIdAndStatus(id, EnrollmentStatus.ACTIVE);
        Integer ability = courseFind.getAbility() != null ? courseFind.getAbility()
                : courseFind.getAcademicCycle().getAbility() != null ? courseFind.getAcademicCycle().getAbility() : 0;
        Integer availableSlots = Math.max(0, ability - totalStudents);

        Double evaluatedPercentage = evaluationsRepository.getEvaluatedPercentageByCourse(id, StatusEnum.CLOSED);
        return courseMapper.toFullResponseDTO(courseFind, totalStudents, availableSlots, evaluatedPercentage);
    }

    @Override
    public CourseEditResponseDTO obtenerOneCourseEdit(Integer id) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con el id: " + id));

        return courseMapper.toEditResponseDTO(courseFind);
    }

    @Transactional
    @Override
    public CourseResponseDTO changeCourseStatus(Integer id, StatusEnum newState) {

        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningún curso con el id: " + id));

        if (courseFind.getStatus() == newState) {
            return courseMapper.toResponseDTO(courseFind);
        }

        if (courseFind.getAcademicCycle().getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede cambiar el estado del curso porque su ciclo está cerrado. Reabra el ciclo primero.");
        }

        if (newState == StatusEnum.CLOSED) {
            academicClosureValidator.requireCourseReadyToClose(id);
        }

        // Cascada: Course -> Period -> Evaluation
        evaluationsRepository.updateEvaluationStatusByCourseId(id, newState);
        periodRespository.updatePeriodStatusByCourseId(id, newState);

        courseFind.setStatus(newState);
        coursesRespository.save(courseFind);
        return courseMapper.toResponseDTO(courseFind);
    }

    @Override
    public AvailablePercentageResponseDTO obtenerAvailablePercentage(Integer id, Integer periodId) {
        if (!coursesRespository.existsById(id)) {
            throw new ResourceNotFoundException("No existe el curso con ID: " + id);
        }

        if (!periodRespository.existsByIdAndCourseId(periodId, id)) {
            throw new ResourceNotFoundException("No existe el periodo con ID: " + periodId + " para el curso con ID: " + id);
        }

        Double currentAccumulated = evaluationsRepository.getAccumulatedPercentage(periodId, null);
        double remaining = 100.0 - currentAccumulated;
        remaining = Math.max(0.0, remaining);

        return new AvailablePercentageResponseDTO(remaining);
    }

    @Override
    @Transactional(readOnly = true)
    public DateRangeAvailableDTO getAvailableRangeDates(Integer id) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con el id: " + id));

        return new DateRangeAvailableDTO(courseFind.getEffectiveStartDate(), courseFind.getEffectiveEndDate());
    }

}
