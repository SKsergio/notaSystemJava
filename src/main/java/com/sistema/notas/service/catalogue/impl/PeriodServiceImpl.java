package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsRequestDTO;
import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodByCycleSubjectResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodRequestDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseEditDto;
import com.sistema.notas.dto.catalogues.Period.PeriodSimpleResponseDto;
import com.sistema.notas.dto.catalogues.Period.PeriodTemplateItemDTO;
import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsResponseDTO.CourseResult;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Period;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.enums.StatusEnum;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.PeriodMapper;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.EvaluationsRepository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.service.catalogue.PeriodService;
import com.sistema.notas.utils.AcademicClosureValidator;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.catalogue.PeriodSpecification;
import com.sistema.notas.utils.DateRangeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PeriodServiceImpl implements PeriodService {

    private final PeriodRespository periodRespository;
    private final PeriodMapper periodMapper;
    private final PageMapper pageMapper;

    //ralaciones
    private final CoursesRespository coursesRespository;
    private final EvaluationsRepository evaluationsRepository;
    private final AcademicClosureValidator academicClosureValidator;
    private final AcademicCycleRepository academicCycleRepository;

    @Override
    @Transactional
    public PeriodResponseDTO save(PeriodRequestDTO period) {

        DateRangeValidator.requireValidOrder(period.startDate(), period.endDate());

        if (periodRespository.existsOverlappingPeriod(period.startDate(), period.endDate(), period.courseId())){
            throw new BadRequestException("Las fechas indicadas se cruzan con un periodo escolar ya existente.");
        }

        Course course = coursesRespository.findById(period.courseId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No existe un curso con ID: " + period.courseId()));

        requireCourseOpen(course);

        if (periodRespository.existsByCourseIdAndNameIgnoreCase(course.getId(), period.name())) {
            throw new BadRequestException("Ya existe un periodo llamado '" + period.name() + "' en este curso.");
        }

        // el periodo debe estar dentro de las fechas efectivas del curso (propias o heredadas del grado)
        DateRangeValidator.requireWithin(period.startDate(), period.endDate(),
                course.getEffectiveStartDate(), course.getEffectiveEndDate(),
                "el periodo", "el curso");

        validateWeight(course.getId(), null, period.weight());

        Period entity = periodMapper.toEntity(period);
        entity.setCourse(course);
        Period saved = periodRespository.save(entity);
        return periodMapper.toResponseDTO(saved);

    }

    @Override
    @Transactional
    public PeriodResponseDTO update(Integer id, PeriodRequestDTO period) {

        Period periodFind = periodRespository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("Periodo con el id: " + id + " no existe.")
        );

        Course course = periodFind.getCourse();

        // Un periodo no se mueve de curso: sus evaluaciones y notas pertenecen a los alumnos de este curso
        if (!course.getId().equals(period.courseId())) {
            throw new BadRequestException("No se puede cambiar el curso de un periodo. Elimínelo y créelo en el curso correcto.");
        }

        requireCourseOpen(course);
        requirePeriodOpen(periodFind);

        if (periodRespository.existsByCourseIdAndNameIgnoreCaseAndIdNot(course.getId(), period.name(), id)) {
            throw new BadRequestException("Ya existe un periodo llamado '" + period.name() + "' en este curso.");
        }

        DateRangeValidator.requireValidOrder(period.startDate(), period.endDate());

        if (periodRespository.existsOverlappingPeriodForUpdate(period.startDate(), period.endDate(), id, course.getId())){
            throw new BadRequestException("Ya existe un periodo establecido para estas fechas");
        }

        DateRangeValidator.requireWithin(period.startDate(), period.endDate(),
                course.getEffectiveStartDate(), course.getEffectiveEndDate(),
                "el periodo", "el curso");

        // validacion inversa: las evaluaciones del periodo deben seguir dentro del nuevo rango
        DateRangeValidator.requireNoChildrenOutside(
                evaluationsRepository.countOutsideRangeByPeriod(id, period.startDate(), period.endDate()),
                "evaluaciones", period.startDate(), period.endDate());

        validateWeight(course.getId(), id, period.weight());

        periodFind = periodMapper.updateEntityFromDTO(period, periodFind);
        return periodMapper.toResponseDTO(periodFind);

    }

    // los pesos de los periodos de un curso no pueden superar el 100%
    private void validateWeight(Integer courseId, Integer excludePeriodId, Double weight) {
        Double accumulated = periodRespository.getAccumulatedWeight(courseId, excludePeriodId);
        if (accumulated + weight > 100.0) {
            double remaining = Math.max(0.0, 100.0 - accumulated);
            throw new BadRequestException(
                    "El peso del periodo excede el 100% del curso. Solo queda un " + remaining + "% disponible.");
        }
    }

    // Crear, editar o eliminar periodos cambia la ponderacion del curso: solo con el curso abierto
    private void requireCourseOpen(Course course) {
        if (course.getStatus() != StatusEnum.OPEN) {
            throw new BadRequestException(
                    "El curso está en estado " + course.getStatus() + ". Solo se pueden modificar periodos de un curso abierto.");
        }
    }

    private void requirePeriodOpen(Period period) {
        if (period.getStatus() != StatusEnum.OPEN) {
            throw new BadRequestException(
                    "El periodo está en estado " + period.getStatus() + ". Solo se puede modificar un periodo abierto.");
        }
    }

    @Override
    @Transactional
    public void delete(Integer id) {
       Period periodFind = periodRespository.findById(id).orElseThrow(
               ()->new ResourceNotFoundException("Periodo con el id: " + id + " no existe.")
       );

       requireCourseOpen(periodFind.getCourse());

       if (evaluationsRepository.existsByPeriodId(id)) {
            throw new BadRequestException("No se puede eliminar el Periodo porque tiene evaluaciones asignadas y activas.");
       }

       periodRespository.delete(periodFind);
    }

    @Override
    public PaginateResponse<PeriodResponseDTO> obtenerPeriodsPaginados(int page, int size, String search, Integer courseId,
                                                                      LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Period> filtros = Specification
                .where(PeriodSpecification.search(search))
                .and(PeriodSpecification.byCourse(courseId))
                .and(CatalogoSpecification.<Period>createdBetween(fromDate, toDate));

        Page<Period> periods = periodRespository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                periods,
                periodMapper::toResponseDTO
        );
    }

    @Override
    public List<PeriodSimpleResponseDto> listartoSelects(Integer courseId) {
        List<Period> periods = courseId != null
                ? periodRespository.findByCourseIdOrderByStartDateAsc(courseId)
                : periodRespository.findAll(Sort.by("startDate"));

        return periods.stream().map(this::toSimpleDto).toList();
    }

    private PeriodSimpleResponseDto toSimpleDto(Period per) {
        return new PeriodSimpleResponseDto(per.getId(), per.getName(), per.getStartDate(), per.getEndDate(),
                per.getCourse().getId());
    }

    @Override
    public List<PeriodByCycleSubjectResponseDTO> periodsByCycleAndSubject(Integer academicCycleId, Integer subjectId) {
        List<Period> periods = periodRespository
                .findByCourseAcademicCycleIdAndCourseSubjectIdOrderByStartDateAsc(academicCycleId, subjectId);

        return periods.stream()
                .map(per -> new PeriodByCycleSubjectResponseDTO(
                        per.getId(),
                        per.getName(),
                        per.getStartDate(),
                        per.getEndDate(),
                        per.getWeight(),
                        per.getStatus(),
                        per.getCourse().getId()))
                .toList();
    }

    @Override
    public List<PeriodSimpleResponseDto> periodsByGrades(Integer academicCycleId) {
        // Trae los periodos de TODOS los cursos del ciclo (uno por materia); courseId permite distinguirlos
        List<Period> periods = periodRespository.findByCourseAcademicCycleIdOrderByStartDateAsc(academicCycleId);

        return periods.stream().map(this::toSimpleDto).toList();
    }

    /**
     * Replica una plantilla de periodos (ej. Trimestre I, II y III) en todos los cursos del ciclo.
     * Solo se aplica a cursos abiertos que aun no tienen periodos; los demas se omiten y se reporta el motivo.
     * Todo ocurre en una transaccion: si algo falla no se crea ningun periodo.
     */
    @Override
    @Transactional
    public GeneratePeriodsResponseDTO generateForCycle(GeneratePeriodsRequestDTO request) {
        AcademicCycle academicCycle = academicCycleRepository.findById(request.academicCycleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un ciclo con ID: " + request.academicCycleId()));

        if (academicCycle.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se pueden generar periodos en un ciclo cerrado.");
        }

        List<PeriodTemplateItemDTO> template = request.periods().stream()
                .sorted(Comparator.comparing(PeriodTemplateItemDTO::startDate))
                .toList();
        validateTemplate(template, academicCycle);

        List<Course> courses = coursesRespository.findByAcademicCycleId(academicCycle.getId());
        if (courses.isEmpty()) {
            throw new BadRequestException("El ciclo no tiene cursos registrados.");
        }

        List<CourseResult> updated = new ArrayList<>();
        List<CourseResult> skipped = new ArrayList<>();
        List<Period> toSave = new ArrayList<>();

        for (Course course : courses) {
            String reason = skipReason(course, template);
            if (reason != null) {
                skipped.add(new CourseResult(course.getId(), course.getName(), reason));
                continue;
            }
            for (PeriodTemplateItemDTO item : template) {
                Period period = new Period();
                period.setName(item.name());
                period.setStartDate(item.startDate());
                period.setEndDate(item.endDate());
                period.setWeight(item.weight());
                period.setCourse(course);
                toSave.add(period);
            }
            updated.add(new CourseResult(course.getId(), course.getName(), template.size() + " periodos creados"));
        }

        periodRespository.saveAll(toSave);
        return new GeneratePeriodsResponseDTO(toSave.size(), updated, skipped);
    }

    // Valida la plantilla por si sola: nombres unicos, sin traslapes, dentro del ciclo y pesos <= 100%
    private void validateTemplate(List<PeriodTemplateItemDTO> template, AcademicCycle academicCycle) {
        Set<String> names = new HashSet<>();
        double totalWeight = 0.0;
        PeriodTemplateItemDTO previous = null;

        for (PeriodTemplateItemDTO item : template) {
            if (!names.add(item.name().trim().toLowerCase())) {
                throw new BadRequestException("La plantilla tiene el nombre '" + item.name() + "' repetido.");
            }

            DateRangeValidator.requireWithin(item.startDate(), item.endDate(),
                    academicCycle.getStartDate(), academicCycle.getEndDate(),
                    "el periodo '" + item.name() + "'", "el ciclo");

            if (previous != null && !item.startDate().isAfter(previous.endDate())) {
                throw new BadRequestException("Los periodos '" + previous.name() + "' y '" + item.name()
                        + "' de la plantilla se cruzan en fechas.");
            }

            totalWeight += item.weight();
            previous = item;
        }

        if (totalWeight > 100.0) {
            throw new BadRequestException("Los pesos de la plantilla suman " + totalWeight + "% y no pueden superar el 100%.");
        }
    }

    // null si el curso puede recibir la plantilla; si no, el motivo por el que se omite
    private String skipReason(Course course, List<PeriodTemplateItemDTO> template) {
        if (course.getStatus() != StatusEnum.OPEN) {
            return "El curso está en estado " + course.getStatus() + ".";
        }
        if (periodRespository.existsByCourseId(course.getId())) {
            return "El curso ya tiene periodos registrados.";
        }
        LocalDate start = course.getEffectiveStartDate();
        LocalDate end = course.getEffectiveEndDate();
        boolean outside = template.stream()
                .anyMatch(item -> item.startDate().isBefore(start) || item.endDate().isAfter(end));
        if (outside) {
            return "Las fechas de la plantilla quedan fuera de las fechas propias del curso (" + start + " a " + end + ").";
        }
        return null;
    }

    @Override
    public PeriodResponseDTO obtenerPeriod(Integer id) {
        Period periodFind = periodRespository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("Periodo con el id: " + id + " no existe.")
        );

        return periodMapper.toResponseDTO(periodFind);
    }

    @Override
    public PeriodResponseEditDto obtenerPeriodEdit(Integer id) {
        Period periodFind = periodRespository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("Periodo con el id: " + id + " no existe.")
        );

        return periodMapper.toEditResponseDTO(periodFind);
    }

    @Transactional
    @Override
    public PeriodResponseDTO changePeriodStatus(Integer id, StatusEnum newState) {
        Period periodFind = periodRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun periodo con el id: " + id));

        if (periodFind.getStatus().equals(newState)){
            return periodMapper.toResponseDTO(periodFind);
        }

        // con el curso cerrado sus periodos quedan congelados (se cerraron en cascada)
        if (periodFind.getCourse().getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede cambiar el estado del periodo porque su curso está cerrado. Reabra el curso primero.");
        }

        if (newState == StatusEnum.CLOSED) {
            academicClosureValidator.requirePeriodReadyToClose(periodFind);
        }

        //cascada de nivel 1
        evaluationsRepository.updateEvaluationStatusByPeriodId(id, newState);

        periodFind.setStatus(newState);
        periodRespository.save(periodFind);
        return periodMapper.toResponseDTO(periodFind);
    }
}
