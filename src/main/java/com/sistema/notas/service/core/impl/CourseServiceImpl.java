package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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
    @Transactional
    public CourseResponseDTO save(CourseRequestDTO courseDto) {
        // La materia no se repite en el ciclo entre cursos raiz; los derivados si pueden repetirla
        if (courseDto.parentId() == null
                && coursesRespository.isCourseDuplicated(courseDto.subjectId(), courseDto.academicCycleId())) {
            throw new BadRequestException("Ya existe un curso con los detalles especificados");
        }

        // validaciones
        Teacher teacher = teacherRepository.findById(courseDto.teacherId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + courseDto.teacherId()));

        Subject subject = subjectRepository.findById(courseDto.subjectId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe una materia con ID: " + courseDto.subjectId()));

        CourseType courseType = findCourseType(courseDto.courseTypeId());
        AcademicCycle academicCycle = resolveAcademicCycle(courseDto.academicCycleId(), courseType);

        // Un ciclo cerrado queda congelado, tambien para reposiciones: se crean sin ciclo y con el curso original
        // como padre, para no alterar las notas ni el cierre del ciclo
        if (isClosed(academicCycle)) {
            throw new BadRequestException("No se pueden crear cursos en un ciclo cerrado. Para una reposición, use un tipo "
                    + "de curso que no requiera ciclo, déjelo sin ciclo e indique el curso original como curso padre.");
        }

        resolveDates(courseDto, academicCycle);

        Course entity = courseMapper.toEntity(courseDto);

        entity.setSubject(subject);
        entity.setTeacher(teacher);
        entity.setAcademicCycle(academicCycle);
        entity.setCourseType(courseType);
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
        AcademicCycle academicCycle = courseFind.getAcademicCycle();
        Integer currentCycleId = academicCycle != null ? academicCycle.getId() : null;
        if (!Objects.equals(currentCycleId, courseDto.academicCycleId())) {
            throw new BadRequestException("No se puede cambiar el ciclo de un curso. Elimínelo y créelo en el ciclo correcto.");
        }

        if (isClosed(academicCycle)) {
            throw new BadRequestException("No se puede editar el curso porque su ciclo está cerrado.");
        }

        if (courseFind.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede editar un curso cerrado. Reábralo primero.");
        }

        // Cambiar la materia cambia que se esta evaluando: solo antes de definir periodos
        if (!courseFind.getSubject().getId().equals(courseDto.subjectId()) && periodRespository.existsByCourseId(id)) {
            throw new BadRequestException("No se puede cambiar la materia de un curso que ya tiene periodos.");
        }

        if (courseDto.parentId() == null
                && coursesRespository.isCourseDuplicatedForUpdate(courseDto.subjectId(), courseDto.academicCycleId(), id)) {
            throw new BadRequestException("Ya existe un curso con estos datos.");
        }

        // validaciones
        Teacher teacher = teacherRepository.findById(courseDto.teacherId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + courseDto.teacherId()));

        Subject subject = subjectRepository.findById(courseDto.subjectId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe una materia con ID: " + courseDto.subjectId()));

        CourseType courseType = findCourseType(courseDto.courseTypeId());
        requireCycleIfNeeded(courseType, courseDto.academicCycleId());

        LocalDate[] range = resolveDates(courseDto, academicCycle);

        DateRangeValidator.requireNoChildrenOutside(
                periodRespository.countOutsideRangeByCourse(id, range[0], range[1]),
                "periodos", range[0], range[1]);

        courseFind.setSubject(subject);
        courseFind.setTeacher(teacher);
        courseFind.setCourseType(courseType);
        applyExtraRelations(courseDto, courseFind, academicCycle, id);

        courseMapper.updateEntityFromDTO(courseDto, courseFind);
        return courseMapper.toResponseDTO(courseFind);
    }

   
    private void applyExtraRelations(CourseRequestDTO courseDto, Course course, AcademicCycle academicCycle, Integer courseId) {
        StudyPlanSubject studyPlanSubject = null;
        if (courseDto.studyPlanSubjectId() != null) {
            studyPlanSubject = studyPlanSubjectRepository.findById(courseDto.studyPlanSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No existe una materia de plan de estudios con ID: " + courseDto.studyPlanSubjectId()));

            if (!studyPlanSubject.getSubject().getId().equals(courseDto.subjectId())) {
                throw new BadRequestException("La materia del plan de estudios no corresponde a la materia del curso.");
            }

            if (academicCycle != null && academicCycle.getDegree() != null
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
        validateRecovery(courseDto, course, parent, courseId);
        course.setParentCourse(parent);
    }

    // Una reposicion suma un porcentaje de su nota a la del curso original, por eso necesita ambos datos
    private void validateRecovery(CourseRequestDTO courseDto, Course course, Course parent, Integer courseId) {
        if (!isReinforcement(course)) {
            if (courseDto.recoveryPercentage() != null) {
                throw new BadRequestException("El porcentaje de reposición solo aplica a cursos de tipo refuerzo.");
            }
            return;
        }

        if (parent == null) {
            throw new BadRequestException("Una reposición debe indicar el curso original como curso padre.");
        }
        if (courseDto.recoveryPercentage() == null) {
            throw new BadRequestException("Una reposición debe indicar el porcentaje que se suma a la nota original.");
        }
        if (isReinforcement(parent)) {
            throw new BadRequestException("El curso padre no puede ser otra reposición; indique el curso original.");
        }
        if (!parent.getSubject().getId().equals(courseDto.subjectId())) {
            throw new BadRequestException("La reposición debe ser de la misma materia que el curso original.");
        }

        // Los inscritos llevaron el curso original actual: cambiarlo sumaria su nota a otro curso
        boolean parentChanged = courseId != null && (course.getParentCourse() == null
                || !course.getParentCourse().getId().equals(parent.getId()));
        if (parentChanged && courseRegistrationRepository.existsByCourseId(courseId)) {
            throw new BadRequestException("No se puede cambiar el curso original de una reposición que ya tiene estudiantes inscritos.");
        }
    }

    private boolean isReinforcement(Course course) {
        return Boolean.TRUE.equals(course.getCourseType().getIsReinforcement());
    }

    private CourseType findCourseType(Integer courseTypeId) {
        return courseTypeRepository.findById(courseTypeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un tipo de curso con ID: " + courseTypeId));
    }

    // null si el curso no lleva ciclo
    private AcademicCycle resolveAcademicCycle(Integer academicCycleId, CourseType courseType) {
        requireCycleIfNeeded(courseType, academicCycleId);
        if (academicCycleId == null) {
            return null;
        }
        return academicCycleRepository.findById(academicCycleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un ciclo académico con ID: " + academicCycleId));
    }

    private void requireCycleIfNeeded(CourseType courseType, Integer academicCycleId) {
        if (academicCycleId == null && !Boolean.FALSE.equals(courseType.getRequireCycle())) {
            throw new BadRequestException(
                    "El ciclo académico es obligatorio para el tipo de curso '" + courseType.getName() + "'.");
        }
    }

    private boolean isClosed(AcademicCycle academicCycle) {
        return academicCycle != null && academicCycle.getStatus() == StatusEnum.CLOSED;
    }

    // Fechas efectivas del curso: las propias o las del ciclo. Sin ciclo no hay de donde heredarlas
    private LocalDate[] resolveDates(CourseRequestDTO courseDto, AcademicCycle academicCycle) {
        if (academicCycle == null) {
            if (courseDto.startDate() == null || courseDto.endDate() == null) {
                throw new BadRequestException("Un curso sin ciclo académico debe tener fecha de inicio y fecha de fin.");
            }
            DateRangeValidator.requireValidOrder(courseDto.startDate(), courseDto.endDate());
            return new LocalDate[]{courseDto.startDate(), courseDto.endDate()};
        }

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
    @Transactional(readOnly = true)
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
    @Transactional(readOnly = true)
    public List<CourseSimpleResponseDTO> listarToSelects() {
        List<Course> courses = coursesRespository.findAll(DefaultSort.CREATION_ASC);

        return courses.stream()
                .map(co -> new CourseSimpleResponseDTO(
                        co.getId(),
                        co.getName(),
                        co.getAcademicCycle() != null ? co.getAcademicCycle().getId() : null,
                        co.getCode(), co.getStatus(), co.getTotalStudents(),
                        co.getYear()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseFullResponseDTO obtenerOneCourse(Integer id) {
        Course courseFind = coursesRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun curso con el id: " + id));

        Integer totalStudents = courseRegistrationRepository.countByCourseIdAndStatus(id, EnrollmentStatus.ACTIVE);
        AcademicCycle academicCycle = courseFind.getAcademicCycle();
        Integer ability = courseFind.getAbility();
        if (ability == null && academicCycle != null) {
            ability = academicCycle.getAbility();
        }
        if (ability == null) {
            ability = 0;
        }
        Integer availableSlots = Math.max(0, ability - totalStudents);

        Double evaluatedPercentage = evaluationsRepository.getEvaluatedPercentageByCourse(id, StatusEnum.CLOSED);
        return courseMapper.toFullResponseDTO(courseFind, totalStudents, availableSlots, evaluatedPercentage);
    }

    @Override
    @Transactional(readOnly = true)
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

        if (isClosed(courseFind.getAcademicCycle())) {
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
    @Transactional(readOnly = true)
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
