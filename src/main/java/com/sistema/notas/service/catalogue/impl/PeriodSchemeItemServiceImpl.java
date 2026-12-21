package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemEditResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemRequestDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.entity.catalogues.PeriodSchemeItem;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.PeriodSchemeItemMapper;
import com.sistema.notas.respository.catalogues.PeriodSchemeItemRepository;
import com.sistema.notas.respository.catalogues.PeriodSchemeRepository;
import com.sistema.notas.service.catalogue.PeriodSchemeItemService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.catalogue.PeriodSchemeItemSpecification;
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
public class PeriodSchemeItemServiceImpl implements PeriodSchemeItemService {

    private final PeriodSchemeItemRepository periodSchemeItemRepository;
    private final PeriodSchemeItemMapper periodSchemeItemMapper;
    private final PageMapper pageMapper;

    //relaciones
    private final PeriodSchemeRepository periodSchemeRepository;

    @Override
    @Transactional
    public PeriodSchemeItemResponseDTO save(PeriodSchemeItemRequestDTO request) {
        PeriodScheme periodScheme = periodSchemeRepository.findById(request.periodSchemeId()).orElseThrow(
                () -> new ResourceNotFoundException("No existe un esquema de periodos con ID: " + request.periodSchemeId())
        );

        if (periodSchemeItemRepository.existsByPeriodSchemeIdAndNameIgnoreCase(periodScheme.getId(), request.name())) {
            throw new BadRequestException("Ya existe un item llamado '" + request.name() + "' en este esquema.");
        }

        if (periodSchemeItemRepository.existsByPeriodSchemeIdAndSortOrder(periodScheme.getId(), request.sortOrder())) {
            throw new BadRequestException("Ya existe un item con el orden " + request.sortOrder() + " en este esquema.");
        }

        validateWeight(periodScheme.getId(), null, request.weight());

        PeriodSchemeItem entity = periodSchemeItemMapper.toEntity(request);
        entity.setPeriodScheme(periodScheme);

        PeriodSchemeItem saved = periodSchemeItemRepository.save(entity);
        return periodSchemeItemMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public PeriodSchemeItemResponseDTO update(Integer id, PeriodSchemeItemRequestDTO request) {
        PeriodSchemeItem itemFind = findOrThrow(id);
        Integer periodSchemeId = itemFind.getPeriodScheme().getId();

        // Un item no se mueve de esquema: se elimina y se crea en el esquema correcto
        if (!periodSchemeId.equals(request.periodSchemeId())) {
            throw new BadRequestException("No se puede cambiar el esquema de un item. Elimínelo y créelo en el esquema correcto.");
        }

        if (periodSchemeItemRepository.existsByPeriodSchemeIdAndNameIgnoreCaseAndIdNot(periodSchemeId, request.name(), id)) {
            throw new BadRequestException("Ya existe un item llamado '" + request.name() + "' en este esquema.");
        }

        if (periodSchemeItemRepository.existsByPeriodSchemeIdAndSortOrderAndIdNot(periodSchemeId, request.sortOrder(), id)) {
            throw new BadRequestException("Ya existe un item con el orden " + request.sortOrder() + " en este esquema.");
        }

        validateWeight(periodSchemeId, id, request.weight());

        periodSchemeItemMapper.updateEntityFromDTO(request, itemFind);
        PeriodSchemeItem updated = periodSchemeItemRepository.save(itemFind);
        return periodSchemeItemMapper.toResponseDTO(updated);
    }

    // los pesos de los items de un esquema no pueden superar el 100%
    private void validateWeight(Integer periodSchemeId, Integer excludeItemId, Double weight) {
        Double accumulated = periodSchemeItemRepository.getAccumulatedWeight(periodSchemeId, excludeItemId);
        if (accumulated + weight > 100.0) {
            double remaining = Math.max(0.0, 100.0 - accumulated);
            throw new BadRequestException(
                    "El peso del item excede el 100% del esquema. Solo queda un " + remaining + "% disponible.");
        }
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        PeriodSchemeItem itemFind = findOrThrow(id);
        periodSchemeItemRepository.delete(itemFind);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginateResponse<PeriodSchemeItemResponseDTO> getPaginated(int page, int size, String search, Integer periodSchemeId,
                                                                     LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<PeriodSchemeItem> filtros = Specification
                .where(PeriodSchemeItemSpecification.search(search))
                .and(PeriodSchemeItemSpecification.byPeriodScheme(periodSchemeId))
                .and(CatalogoSpecification.<PeriodSchemeItem>createdBetween(fromDate, toDate));

        Page<PeriodSchemeItem> result = periodSchemeItemRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                periodSchemeItemMapper::toResponseDTO
        );
    }

    @Override
    public List<PeriodSchemeItemSimpleResponseDTO> getSelect(Integer periodSchemeId) {
        List<PeriodSchemeItem> items = periodSchemeId != null
                ? periodSchemeItemRepository.findByPeriodSchemeIdOrderBySortOrderAsc(periodSchemeId)
                : periodSchemeItemRepository.findAllByOrderByPeriodSchemeIdAscSortOrderAsc();

        return items.stream()
                .map(periodSchemeItemMapper::toSimpleResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodSchemeItemResponseDTO findById(Integer id) {
        return periodSchemeItemMapper.toResponseDTO(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodSchemeItemEditResponseDTO findEditById(Integer id) {
        return periodSchemeItemMapper.toEditResponseDTO(findOrThrow(id));
    }

    private PeriodSchemeItem findOrThrow(Integer id) {
        return periodSchemeItemRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El item de esquema con el id: " + id + " no existe")
        );
    }
}
