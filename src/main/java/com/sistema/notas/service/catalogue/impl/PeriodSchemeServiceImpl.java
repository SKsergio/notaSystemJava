package com.sistema.notas.service.catalogue.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistema.notas.dto.catalogues.CatalogueRequestDto;
import com.sistema.notas.dto.catalogues.CatalogueResponseDTO;
import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.CatalogueMapper;
import com.sistema.notas.respository.catalogues.EducationLevelRepository;
import com.sistema.notas.respository.catalogues.PeriodSchemeItemRepository;
import com.sistema.notas.respository.catalogues.PeriodSchemeRepository;
import com.sistema.notas.respository.catalogues.StudyPlanRepository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.service.catalogue.PeriodSchemeService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PeriodSchemeServiceImpl implements PeriodSchemeService {

    private final PeriodSchemeRepository periodSchemeRepository;
    private final CatalogueMapper catalogueMapper;
    private final PageMapper pageMapper;

    //relaciones
    private final PeriodSchemeItemRepository periodSchemeItemRepository;
    private final EducationLevelRepository educationLevelRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;

    @Override
    @Transactional
    public CatalogueResponseDTO save(CatalogueRequestDto periodScheme) {
        if (periodSchemeRepository.existsByCode(periodScheme.code())) {
            throw new BadRequestException("Ya existe un esquema de periodos con el codigo.");
        }

        PeriodScheme entity = catalogueMapper.toEntity(periodScheme, PeriodScheme::new);

        PeriodScheme saved = periodSchemeRepository.save(entity);
        return catalogueMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CatalogueResponseDTO update(Integer id, CatalogueRequestDto periodScheme) {
        PeriodScheme oldPeriodScheme = findOrThrow(id);

        if (periodSchemeRepository.existsByCodeAndIdNot(periodScheme.code(), id)) {
            throw new BadRequestException("Ya existe un esquema de periodos con el codigo.");
        }

        catalogueMapper.updateEntity(periodScheme, oldPeriodScheme);

        PeriodScheme updated = periodSchemeRepository.save(oldPeriodScheme);
        return catalogueMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        PeriodScheme oldPeriodScheme = findOrThrow(id);

        if (educationLevelRepository.existsByPeriodSchemeId(id)) {
            throw new BadRequestException("No se puede eliminar el esquema porque tiene Niveles Educativos asignados y activos.");
        }

        if (studyPlanRepository.existsByPeriodSchemeId(id)) {
            throw new BadRequestException("No se puede eliminar el esquema porque tiene Planes de Estudio asignados y activos.");
        }

        if (studyPlanSubjectRepository.existsByPeriodSchemeId(id)) {
            throw new BadRequestException("No se puede eliminar el esquema porque está asignado a materias de Planes de Estudio.");
        }

        // los items son parte del esquema: se eliminan junto con el
        periodSchemeItemRepository.softDeleteByPeriodSchemeId(id);
        periodSchemeRepository.delete(oldPeriodScheme);
    }

    @Override
    public PaginateResponse<CatalogueResponseDTO> getPaginatedPeriodSchemes(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<PeriodScheme> filtros = Specification
                .where(CatalogoSpecification.<PeriodScheme>searchContains(search))
                .and(CatalogoSpecification.<PeriodScheme>createdBetween(fromDate, toDate));

        Page<PeriodScheme> result = periodSchemeRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                catalogueMapper::toResponse
        );
    }

    @Override
    public List<CatalogueSimpleResponseDTO> getPeriodSchemeSelect() {
        return periodSchemeRepository.findAll().stream()
                .map(sc -> new CatalogueSimpleResponseDTO(sc.getId(), sc.getName()))
                .toList();
    }

    @Override
    public CatalogueResponseDTO findById(Integer id) {
        return catalogueMapper.toResponse(findOrThrow(id));
    }

    private PeriodScheme findOrThrow(Integer id) {
        return periodSchemeRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El esquema de periodos con el id: " + id + " no existe")
        );
    }
}
