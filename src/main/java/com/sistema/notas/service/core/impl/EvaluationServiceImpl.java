package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.dto.core.evaluations.*;
import com.sistema.notas.entity.catalogues.Period;
import com.sistema.notas.entity.enums.StatusEnum;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.core.Evaluation;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.EvaluationsMapper;
import com.sistema.notas.respository.core.EvaluationDetailRepository;
import com.sistema.notas.respository.core.EvaluationsRepository;
import com.sistema.notas.service.core.EvaluationService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.evaluation.EvaluationSpecification;
import com.sistema.notas.utils.DateRangeValidator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationsRepository evaluationsRepository;
    private final EvaluationsMapper evaluationsMapper;
    private final PageMapper pageMapper;

    // relaciones
    private final PeriodRespository periodRespository;
    private final EvaluationDetailRepository evaluationDetailRepository;

    @Override
    @Transactional
    public EvaluationsResponseDTO save(EvaluationRequestDTO evaluationDTO) {
        DateRangeValidator.requireValidOrder(evaluationDTO.startDate(), evaluationDTO.endDate());

        Period period = periodRespository.findById(evaluationDTO.periodId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe un periodo con el ID: " + evaluationDTO.periodId()));

        requirePeriodOpen(period);

        DateRangeValidator.requireWithin(evaluationDTO.startDate(), evaluationDTO.endDate(),
                period.getStartDate(), period.getEndDate(),
                "la evaluación", "el periodo");

        if (evaluationsRepository.existsByPeriodIdAndNameIgnoreCase(period.getId(), evaluationDTO.name())) {
            throw new BadRequestException("Ya existe una evaluación llamada '" + evaluationDTO.name() + "' en este periodo.");
        }

        // las evaluaciones de un periodo suman 100%
        Double currentAccumulated = evaluationsRepository.getAccumulatedPercentage(period.getId(), null);
        if (currentAccumulated + evaluationDTO.percentage() > 100.0) {
            double remaining = 100.0 - currentAccumulated;
            throw new BadRequestException(
                    "No se puede crear la evaluación. El periodo solo tiene un " + remaining + "% disponible.");
        }

        Evaluation evaluation = evaluationsMapper.toEntity(evaluationDTO);
        evaluation.setPeriod(period);
        Evaluation saved = evaluationsRepository.save(evaluation);

        return evaluationsMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public EvaluationsResponseDTO update(Integer id, EvaluationRequestDTO evaluationDTO) {
        Evaluation evaluationFind = evaluationsRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna evaluación con el id: " + id));

        requireEvaluationOpen(evaluationFind);
        requirePeriodOpen(evaluationFind.getPeriod());

        DateRangeValidator.requireValidOrder(evaluationDTO.startDate(), evaluationDTO.endDate());

        Period period = periodRespository.findById(evaluationDTO.periodId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe un periodo con el ID: " + evaluationDTO.periodId()));

        // Se permite mover la evaluacion a otro periodo (ej. se registro en el trimestre equivocado),
        // pero solo dentro del mismo curso: sus notas son de los alumnos inscritos en ese curso.
        if (!period.getId().equals(evaluationFind.getPeriod().getId())) {
            if (!period.getCourse().getId().equals(evaluationFind.getPeriod().getCourse().getId())) {
                throw new BadRequestException("No se puede mover la evaluación a un periodo de otro curso.");
            }
            requirePeriodOpen(period);
        }

        DateRangeValidator.requireWithin(evaluationDTO.startDate(), evaluationDTO.endDate(),
                period.getStartDate(), period.getEndDate(),
                "la evaluación", "el periodo");

        if (evaluationsRepository.existsByPeriodIdAndNameIgnoreCaseAndIdNot(period.getId(), evaluationDTO.name(), id)) {
            throw new BadRequestException("Ya existe una evaluación llamada '" + evaluationDTO.name() + "' en este periodo.");
        }

        // se valida contra el periodo DESTINO (la evaluacion pudo cambiar de periodo)
        Double currentAccumulated = evaluationsRepository.getAccumulatedPercentage(period.getId(), id);
        if (currentAccumulated + evaluationDTO.percentage() > 100.0) {
            double remaining = 100.0 - currentAccumulated;
            throw new BadRequestException(
                    "No se puede actualizar la evaluación. El periodo solo tiene un " + remaining + "% disponible.");
        }

        evaluationFind.setPeriod(period);
        evaluationsMapper.updateEntityFromDTO(evaluationDTO, evaluationFind);
        return evaluationsMapper.toResponseDTO(evaluationFind);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Evaluation evaluationFind = evaluationsRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna evaluación con el id: " + id));

        requirePeriodOpen(evaluationFind.getPeriod());

        if (evaluationDetailRepository.existsByEvaluationId(id)) {
            throw new BadRequestException("No se puede eliminar la evaluación porque ya tiene notas registradas.");
        }

        evaluationsRepository.delete(evaluationFind);
    }

    // Crear, editar o eliminar evaluaciones cambia la ponderacion del periodo: solo con el periodo abierto
    private void requirePeriodOpen(Period period) {
        if (period.getStatus() != StatusEnum.OPEN) {
            throw new BadRequestException(
                    "El periodo está en estado " + period.getStatus() + ". Solo se pueden modificar evaluaciones de un periodo abierto.");
        }
    }

    private void requireEvaluationOpen(Evaluation evaluation) {
        if (evaluation.getStatus() != StatusEnum.OPEN) {
            throw new BadRequestException(
                    "La evaluación está en estado " + evaluation.getStatus() + ". Solo se puede modificar una evaluación abierta.");
        }
    }

    @Override
    public PaginateResponse<EvaluationsResponseDTO> obtenerEvaluations(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = DefaultSort.page(page, size);

        Specification<Evaluation> filtros = Specification
                .where(EvaluationSpecification.search(search))
                .and(CatalogoSpecification.<Evaluation>createdBetween(fromDate, toDate));

        Page<Evaluation> evaluations = evaluationsRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                evaluations,
                evaluationsMapper::toResponseDTO);
    }

    @Override
    public List<EvaluationSimpleResponse> listarToSelects() {
        List<Evaluation> evaluations = evaluationsRepository.findAll(DefaultSort.CREATION_ASC);

        return evaluations.stream()
                .map(ev -> new EvaluationSimpleResponse(
                        ev.getId(),
                        ev.getName(),
                        ev.getStatus(),
                        ev.getPeriod().getCourse().getName(),
                        ev.getDaysRemaning()))
                .toList();
    }

    @Override
    public EvaluationFullResponseDTO obtenerOneEvaluation(Integer id) {
        Evaluation evaluationFind = evaluationsRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna evaluación con el id: " + id));
        return evaluationsMapper.toFullResponseDTO(evaluationFind);
    }

    @Transactional
    @Override
    public EvaluationsResponseDTO changeEvaluationStatus(Integer id, StatusEnum status) {
        Evaluation evaluationFind = evaluationsRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna evaluación con el id: " + id));

        if (evaluationFind.getStatus().equals(status)) {
            return evaluationsMapper.toResponseDTO(evaluationFind);
        }

        // con el periodo cerrado sus evaluaciones quedan congeladas (se cerraron en cascada)
        if (evaluationFind.getPeriod().getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede cambiar el estado de la evaluación porque su periodo está cerrado. Reabra el periodo primero.");
        }

        evaluationFind.setStatus(status);
        return evaluationsMapper.toResponseDTO(evaluationFind);
    }

    @Override
    public EvaluationEditResponse obtenerEditResponse(Integer id) {

        Evaluation evaluationFind = evaluationsRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna evaluación con el id: " + id));

        return evaluationsMapper.toEditResponseDTO(evaluationFind);
    }

}
