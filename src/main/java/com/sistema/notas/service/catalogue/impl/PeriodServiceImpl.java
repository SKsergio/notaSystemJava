package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.PeriodRequestDTO;
import com.sistema.notas.dto.catalogues.PeriodResponseDTO;
import com.sistema.notas.dto.catalogues.PeriodResponseEditDto;
import com.sistema.notas.dto.catalogues.PeriodSimpleResponseDto;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Period;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.enums.StatusEnum;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.PeriodMapper;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.EvaluationsRepository;
import com.sistema.notas.service.catalogue.PeriodService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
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
import java.util.List;

@Service
@RequiredArgsConstructor
public class PeriodServiceImpl implements PeriodService {

    private final PeriodRespository periodRespository;
    private final PeriodMapper periodMapper;
    private final PageMapper pageMapper;

    //ralaciones
    private final CoursesRespository coursesRespository;
    private final EvaluationsRepository evaluationsRepository;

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

        DateRangeValidator.requireValidOrder(period.startDate(), period.endDate());

        if (periodRespository.existsOverlappingPeriodForUpdate(period.startDate(), period.endDate(), id, period.courseId())){
            throw new BadRequestException("Ya existe un periodo establecido para estas fechas");
        }

        Course course = coursesRespository.findById(period.courseId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No existe un curso con ID: " + period.courseId()));

        DateRangeValidator.requireWithin(period.startDate(), period.endDate(),
                course.getEffectiveStartDate(), course.getEffectiveEndDate(),
                "el periodo", "el curso");

        // validacion inversa: las evaluaciones del periodo deben seguir dentro del nuevo rango
        DateRangeValidator.requireNoChildrenOutside(
                evaluationsRepository.countOutsideRangeByPeriod(id, period.startDate(), period.endDate()),
                "evaluaciones", period.startDate(), period.endDate());

        validateWeight(course.getId(), id, period.weight());

        periodFind = periodMapper.updateEntityFromDTO(period, periodFind);
        periodFind.setCourse(course);
        return periodMapper.toResponseDTO(periodRespository.save(periodFind));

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

    @Override
    public void delete(Integer id) {
       Period periodFind = periodRespository.findById(id).orElseThrow(
               ()->new ResourceNotFoundException("Periodo con el id: " + id + " no existe.")
       );

       if (evaluationsRepository.existsByPeriodId(id)) {
            throw new BadRequestException("No se puede eliminar el Periodo porque tiene evaluaciones asignadas y activas.");
       }

       periodRespository.delete(periodFind);
    }

    @Override
    public PaginateResponse<PeriodResponseDTO> obtenerPeriodsPaginados(int page, int size, LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Period> filtros = Specification.
                where(CatalogoSpecification.<Period>createdBetween(fromDate, toDate));

        Page<Period> periods = periodRespository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                periods,
                periodMapper::toResponseDTO
        );
    }

    @Override
    public List<PeriodSimpleResponseDto> listartoSelects() {
        List<Period> periods = periodRespository.findAll();

        return periods.stream()
                .map(per -> new PeriodSimpleResponseDto(per.getId(), per.getStartDate(), per.getEndDate()))
                .toList();
    }

    @Override
    public List<PeriodSimpleResponseDto> periodsByGrades(Integer gradeDetailId) {
        List<Period> periods = periodRespository.findByCourseGradeDetailId(gradeDetailId);

        return periods.stream()
                .map(per -> new PeriodSimpleResponseDto(per.getId(), per.getStartDate(), per.getEndDate()))
                .toList();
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

        //cascada de nivel 1
        evaluationsRepository.updateEvaluationStatusByPeriodId(id, newState);

        periodFind.setStatus(newState);
        periodRespository.save(periodFind);
        return periodMapper.toResponseDTO(periodFind);
    }
}
