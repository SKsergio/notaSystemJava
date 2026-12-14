package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemEditResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemRequestDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

import java.time.LocalDate;
import java.util.List;

public interface PeriodSchemeItemService {
    PeriodSchemeItemResponseDTO save(PeriodSchemeItemRequestDTO request);

    PeriodSchemeItemResponseDTO update(Integer id, PeriodSchemeItemRequestDTO request);

    void delete(Integer id);

    PaginateResponse<PeriodSchemeItemResponseDTO> getPaginated(int page, int size, String search, Integer periodSchemeId,
                                                              LocalDate fromDate, LocalDate toDate);

    List<PeriodSchemeItemSimpleResponseDTO> getSelect(Integer periodSchemeId);

    PeriodSchemeItemResponseDTO findById(Integer id);

    PeriodSchemeItemEditResponseDTO findEditById(Integer id);
}
