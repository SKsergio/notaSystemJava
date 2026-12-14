package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanEditResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanRequestDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.EducationLevel;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.StudyPlanMapper;
import com.sistema.notas.respository.catalogues.EducationLevelRepository;
import com.sistema.notas.respository.catalogues.PeriodSchemeRepository;
import com.sistema.notas.respository.catalogues.StudyPlanRepository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.service.catalogue.StudyPlanService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.catalogue.StudyPlanSpecification;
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
public class StudyPlanServiceImpl implements StudyPlanService {

    private final StudyPlanRepository studyPlanRepository;
    private final StudyPlanMapper studyPlanMapper;
    private final PageMapper pageMapper;

    //relaciones
    private final EducationLevelRepository educationLevelRepository;
    private final PeriodSchemeRepository periodSchemeRepository;
    private final AcademicCycleRepository academicCycleRepository;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;

    @Override
    @Transactional
    public StudyPlanResponseDTO save(StudyPlanRequestDTO request) {
        validateDates(request);

        if (studyPlanRepository.existsByNameIgnoreCaseAndVersionIgnoreCase(request.name(), request.version())) {
            throw new BadRequestException("Ya existe un plan de estudios '" + request.name() + "' con la versión " + request.version() + ".");
        }

        StudyPlan entity = studyPlanMapper.toEntity(request);
        entity.setEducationLevel(findEducationLevel(request.educationLevelId()));
        entity.setPeriodScheme(findPeriodSchemeOrNull(request.periodSchemeId()));

        StudyPlan saved = studyPlanRepository.save(entity);
        return studyPlanMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public StudyPlanResponseDTO update(Integer id, StudyPlanRequestDTO request) {
        StudyPlan planFind = findOrThrow(id);

        validateDates(request);

        if (studyPlanRepository.existsByNameIgnoreCaseAndVersionIgnoreCaseAndIdNot(request.name(), request.version(), id)) {
            throw new BadRequestException("Ya existe un plan de estudios '" + request.name() + "' con la versión " + request.version() + ".");
        }

        studyPlanMapper.updateEntityFromDTO(request, planFind);

        if (!planFind.getEducationLevel().getId().equals(request.educationLevelId())) {
            planFind.setEducationLevel(findEducationLevel(request.educationLevelId()));
        }
        planFind.setPeriodScheme(findPeriodSchemeOrNull(request.periodSchemeId()));

        StudyPlan updated = studyPlanRepository.save(planFind);
        return studyPlanMapper.toResponseDTO(updated);
    }

    // effective_to es opcional (NULL = vigente); si viene no puede ser anterior a effective_from
    private void validateDates(StudyPlanRequestDTO request) {
        if (request.effectiveTo() != null) {
            DateRangeValidator.requireValidOrder(request.effectiveFrom(), request.effectiveTo());
        }
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        StudyPlan planFind = findOrThrow(id);

        if (academicCycleRepository.existsByStudyPlanId(id)) {
            throw new BadRequestException("No se puede eliminar el plan de estudios porque está asignado a ciclos académicos.");
        }

        if (studyPlanSubjectRepository.existsByStudyPlanId(id)) {
            throw new BadRequestException("No se puede eliminar el plan de estudios porque tiene materias asignadas. Elimínelas primero.");
        }

        studyPlanRepository.delete(planFind);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginateResponse<StudyPlanResponseDTO> getPaginated(int page, int size, String search, Integer educationLevelId,
                                                              Boolean onlyCurrent, LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<StudyPlan> filtros = Specification
                .where(StudyPlanSpecification.search(search))
                .and(StudyPlanSpecification.byEducationLevel(educationLevelId))
                .and(StudyPlanSpecification.onlyCurrent(onlyCurrent))
                .and(CatalogoSpecification.<StudyPlan>createdBetween(fromDate, toDate));

        Page<StudyPlan> result = studyPlanRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                studyPlanMapper::toResponseDTO
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudyPlanSimpleResponseDTO> getSelect(Integer educationLevelId) {
        List<StudyPlan> plans = educationLevelId != null
                ? studyPlanRepository.findByEducationLevelIdOrderByEffectiveFromDesc(educationLevelId)
                : studyPlanRepository.findAllByOrderByEffectiveFromDesc();

        return plans.stream()
                .map(studyPlanMapper::toSimpleResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudyPlanResponseDTO findById(Integer id) {
        return studyPlanMapper.toResponseDTO(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StudyPlanEditResponseDTO findEditById(Integer id) {
        return studyPlanMapper.toEditResponseDTO(findOrThrow(id));
    }

    private StudyPlan findOrThrow(Integer id) {
        return studyPlanRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El plan de estudios con el id: " + id + " no existe")
        );
    }

    // solo los niveles marcados con "usa plan de estudios" pueden tener planes
    private EducationLevel findEducationLevel(Integer educationLevelId) {
        EducationLevel level = educationLevelRepository.findById(educationLevelId).orElseThrow(
                () -> new ResourceNotFoundException("No existe un nivel educativo con ID: " + educationLevelId)
        );
        if (!Boolean.TRUE.equals(level.getUsesStudyPlan())) {
            throw new BadRequestException("El nivel educativo '" + level.getName() + "' no usa plan de estudios.");
        }
        return level;
    }

    private PeriodScheme findPeriodSchemeOrNull(Integer periodSchemeId) {
        if (periodSchemeId == null) {
            return null;
        }
        return periodSchemeRepository.findById(periodSchemeId).orElseThrow(
                () -> new ResourceNotFoundException("No existe un esquema de periodos con ID: " + periodSchemeId)
        );
    }
}
