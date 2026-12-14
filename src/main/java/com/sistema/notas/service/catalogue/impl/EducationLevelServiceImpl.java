package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelEditResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelRequestDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.EducationLevel;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.EducationLevelMapper;
import com.sistema.notas.respository.catalogues.DegreeRespository;
import com.sistema.notas.respository.catalogues.EducationLevelRepository;
import com.sistema.notas.respository.catalogues.PeriodSchemeRepository;
import com.sistema.notas.respository.catalogues.StudyPlanRepository;
import com.sistema.notas.service.catalogue.EducationLevelService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.catalogue.EducationLevelSpecification;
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
public class EducationLevelServiceImpl implements EducationLevelService {

    private final EducationLevelRepository educationLevelRepository;
    private final EducationLevelMapper educationLevelMapper;
    private final PageMapper pageMapper;

    //relaciones
    private final PeriodSchemeRepository periodSchemeRepository;
    private final DegreeRespository degreeRespository;
    private final StudyPlanRepository studyPlanRepository;

    @Override
    @Transactional
    public EducationLevelResponseDTO save(EducationLevelRequestDTO request) {
        if (educationLevelRepository.existsByCode(request.code())) {
            throw new BadRequestException("Ya existe un nivel educativo con el codigo.");
        }

        EducationLevel entity = educationLevelMapper.toEntity(request);
        entity.setPeriodScheme(findPeriodScheme(request.periodSchemeId()));

        EducationLevel saved = educationLevelRepository.save(entity);
        return educationLevelMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public EducationLevelResponseDTO update(Integer id, EducationLevelRequestDTO request) {
        EducationLevel levelFind = findOrThrow(id);

        if (educationLevelRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new BadRequestException("Ya existe un nivel educativo con el codigo.");
        }

        educationLevelMapper.updateEntityFromDTO(request, levelFind);

        if (!levelFind.getPeriodScheme().getId().equals(request.periodSchemeId())) {
            levelFind.setPeriodScheme(findPeriodScheme(request.periodSchemeId()));
        }

        EducationLevel updated = educationLevelRepository.save(levelFind);
        return educationLevelMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        EducationLevel levelFind = findOrThrow(id);

        if (degreeRespository.existsByEducationLevelId(id)) {
            throw new BadRequestException("No se puede eliminar el Nivel Educativo porque tiene Grados asignados y activos.");
        }

        if (studyPlanRepository.existsByEducationLevelId(id)) {
            throw new BadRequestException("No se puede eliminar el Nivel Educativo porque tiene Planes de Estudio asignados y activos.");
        }

        educationLevelRepository.delete(levelFind);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginateResponse<EducationLevelResponseDTO> getPaginated(int page, int size, String search, Integer periodSchemeId,
                                                                   LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<EducationLevel> filtros = Specification
                .where(CatalogoSpecification.<EducationLevel>searchContains(search))
                .and(EducationLevelSpecification.byPeriodScheme(periodSchemeId))
                .and(CatalogoSpecification.<EducationLevel>createdBetween(fromDate, toDate));

        Page<EducationLevel> result = educationLevelRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                educationLevelMapper::toResponseDTO
        );
    }

    @Override
    public List<CatalogueSimpleResponseDTO> getSelect() {
        return educationLevelRepository.findAll().stream()
                .map(level -> new CatalogueSimpleResponseDTO(level.getId(), level.getName()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EducationLevelResponseDTO findById(Integer id) {
        return educationLevelMapper.toResponseDTO(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EducationLevelEditResponseDTO findEditById(Integer id) {
        return educationLevelMapper.toEditResponseDTO(findOrThrow(id));
    }

    private EducationLevel findOrThrow(Integer id) {
        return educationLevelRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El nivel educativo con el id: " + id + " no existe")
        );
    }

    private PeriodScheme findPeriodScheme(Integer periodSchemeId) {
        return periodSchemeRepository.findById(periodSchemeId).orElseThrow(
                () -> new ResourceNotFoundException("No existe un esquema de periodos con ID: " + periodSchemeId)
        );
    }
}
