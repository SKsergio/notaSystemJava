package com.sistema.notas.service.catalogue;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.dto.catalogues.CatalogueRequestDto;
import com.sistema.notas.dto.catalogues.CatalogueResponseDTO;
import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

public interface PeriodSchemeService {
    CatalogueResponseDTO save(CatalogueRequestDto periodScheme);

    CatalogueResponseDTO update(Integer id, CatalogueRequestDto periodScheme);

    void delete(Integer id);

    PaginateResponse<CatalogueResponseDTO> getPaginatedPeriodSchemes(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate);

    List<CatalogueSimpleResponseDTO> getPeriodSchemeSelect();

    CatalogueResponseDTO findById(Integer id);
}
